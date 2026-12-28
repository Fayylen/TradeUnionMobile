<?php
function app_api_get_bearer_token() {
  $h = $_SERVER['HTTP_AUTHORIZATION'] ?? '';
  if (!$h && function_exists('apache_request_headers')) {
    $headers = apache_request_headers();
    if (isset($headers['Authorization'])) $h = $headers['Authorization'];
  }
  if (!$h) return null;
  if (preg_match('/Bearer\s+(.*)$/i', $h, $m)) return trim($m[1]);
  return null;
}

function app_api_require_user_from_access() {
  $token = app_api_get_bearer_token();
  $user = app_api_verify_access_token($token);
  if (!$user) return null;
  wp_set_current_user($user->ID);
  return $user;
}

function app_api_current_user_from_access_optional() {
  $token = app_api_get_bearer_token();
  if (!$token) return null;

  $user = app_api_verify_access_token($token);
  if (!$user) return null;

  wp_set_current_user($user->ID);
  return $user;
}

function app_api_perm_logged_in() {
  return (bool) app_api_require_user_from_access();
}

function app_api_perm_admin() {
  $user = app_api_require_user_from_access();
  if (!$user) return false;
  return user_can($user, 'manage_options'); // admin
}

function app_api_first_user_meta_value($user_id, $keys) {
  foreach ($keys as $key) {
    $value = trim((string) get_user_meta($user_id, $key, true));
    if ($value !== '') return $value;
  }
  return '';
}

function app_api_normalize_phone($phone) {
  $phone = preg_replace('/\D+/', '', (string) $phone);
  if (strlen($phone) === 10) {
    $phone = '7' . $phone;
  } elseif (strlen($phone) === 11 && $phone[0] === '8') {
    $phone = '7' . substr($phone, 1);
  }
  return preg_match('/^7\d{10}$/', $phone) ? $phone : '';
}

function app_api_find_user_by_phone_and_employee_number($phone, $employee_number) {
  $phone = app_api_normalize_phone($phone);
  $employee_number = preg_replace('/\D+/', '', (string) $employee_number);

  if ($phone === '' || $employee_number === '') {
    return null;
  }

  $users = get_users([
    'number' => 1,
    'fields' => 'all',
    'meta_query' => [
      'relation' => 'AND',
      [
        'key' => 'phone',
        'value' => $phone,
        'compare' => '=',
      ],
      [
        'key' => 'employee_number',
        'value' => $employee_number,
        'compare' => '=',
      ],
    ],
  ]);

  return !empty($users) ? $users[0] : null;
}

function app_api_make_registration_captcha() {
  $left = random_int(2, 9);
  $right = random_int(2, 9);
  $token = wp_generate_password(32, false, false);

  set_transient('app_api_registration_captcha_' . $token, [
    'answer' => (string) ($left + $right),
  ], 10 * MINUTE_IN_SECONDS);

  return [
    'question' => $left . ' + ' . $right,
    'token' => $token,
    'expires_at' => gmdate('c', time() + 10 * MINUTE_IN_SECONDS),
  ];
}

function app_api_generate_registration_sms_code() {
  if (function_exists('child_generate_sms_code')) {
    return child_generate_sms_code();
  }

  return (string) random_int(100000, 999999);
}

function app_api_send_registration_sms($phone, $code) {
  if (!function_exists('child_send_sms')) {
    return new WP_Error(
      'sms_gateway_not_available',
      'SMS Aero не подключен для мобильного API. Проверьте подключение функции child_send_sms в теме сайта.'
    );
  }

  $message = sprintf('Код подтверждения регистрации: %s. Никому не сообщайте код.', $code);
  return child_send_sms($phone, $message);
}

function app_api_start_registration_request($full_name, $employee_number, $phone, $captcha_answer, $captcha_token) {
  $full_name = trim(preg_replace('/\s+/', ' ', (string) $full_name));
  $employee_number = preg_replace('/\D+/', '', (string) $employee_number);
  $phone = app_api_normalize_phone($phone);
  $captcha_answer = trim((string) $captcha_answer);
  $captcha_token = sanitize_text_field((string) $captcha_token);

  if ($full_name === '' || $employee_number === '' || $phone === '' || $captcha_answer === '' || $captcha_token === '') {
    return app_api_err('Заполните ФИО, табельный номер, телефон и контрольный вопрос', 422);
  }

  if (strlen($employee_number) !== 8) {
    return app_api_err('Табельный номер должен состоять ровно из 8 цифр', 422);
  }

  $captcha = get_transient('app_api_registration_captcha_' . $captcha_token);
  if (!is_array($captcha) || !isset($captcha['answer']) || (string) $captcha['answer'] !== $captcha_answer) {
    return app_api_err('Неверный ответ на контрольный вопрос', 422);
  }
  delete_transient('app_api_registration_captcha_' . $captcha_token);

  if (app_api_find_user_by_phone_and_employee_number($phone, $employee_number)) {
    return app_api_err('Пользователь с таким телефоном и табельным номером уже существует', 409);
  }

  $pending_token = wp_generate_password(40, false, false);
  $sms_code = app_api_generate_registration_sms_code();
  $sms_result = app_api_send_registration_sms($phone, $sms_code);
  if (is_wp_error($sms_result)) {
    return app_api_err($sms_result->get_error_message(), 502);
  }

  set_transient('app_api_registration_pending_' . $pending_token, [
    'full_name' => $full_name,
    'employee_number' => $employee_number,
    'phone' => $phone,
    'sms_code_hash' => wp_hash_password($sms_code),
    'sms_attempts' => 0,
  ], 15 * MINUTE_IN_SECONDS);

  return app_api_ok([
    'pending_token' => $pending_token,
    'phone' => $phone,
    'message' => 'Код подтверждения отправлен по SMS.',
    'expires_in' => 900,
    'resend_in' => 60,
  ]);
}

function app_api_verify_registration_request($pending_token, $sms_code) {
  $pending_token = sanitize_text_field((string) $pending_token);
  $sms_code = preg_replace('/\D+/', '', (string) $sms_code);
  $pending = get_transient('app_api_registration_pending_' . $pending_token);

  if (!is_array($pending)) {
    return app_api_err('Сессия регистрации истекла. Заполните форму заново.', 410);
  }

  $attempts = (int) ($pending['sms_attempts'] ?? 0);
  if ($attempts >= 5) {
    delete_transient('app_api_registration_pending_' . $pending_token);
    return app_api_err('Превышено число попыток. Заполните форму заново.', 429);
  }

  if (empty($pending['sms_code_hash']) || !wp_check_password($sms_code, $pending['sms_code_hash'])) {
    $pending['sms_attempts'] = $attempts + 1;
    set_transient('app_api_registration_pending_' . $pending_token, $pending, 15 * MINUTE_IN_SECONDS);
    return app_api_err('Неверный код из SMS', 422);
  }

  $existing_user = app_api_find_user_by_phone_and_employee_number($pending['phone'], $pending['employee_number']);
  if ($existing_user) {
    delete_transient('app_api_registration_pending_' . $pending_token);
    return app_api_err('Пользователь с таким телефоном и табельным номером уже существует', 409);
  }

  $login_base = 'employee_' . $pending['employee_number'];
  $login = $login_base;
  $suffix = 1;
  while (username_exists($login)) {
    $suffix++;
    $login = $login_base . '_' . $suffix;
  }

  $user_id = wp_insert_user([
    'user_login' => $login,
    'user_pass' => wp_generate_password(24, true, true),
    'display_name' => $pending['full_name'],
    'role' => 'subscriber',
  ]);

  if (is_wp_error($user_id)) {
    return app_api_err('Не удалось создать заявку на регистрацию', 500, ['details' => $user_id->get_error_message()]);
  }

  update_user_meta($user_id, 'phone', $pending['phone']);
  update_user_meta($user_id, 'employee_number', $pending['employee_number']);
  update_user_meta($user_id, 'registration_status', 'pending');
  update_user_meta($user_id, 'registration_requested_at', current_time('mysql'));

  delete_transient('app_api_registration_pending_' . $pending_token);

  return app_api_ok([
    'request_id' => (int) $user_id,
    'message' => 'Заявка на регистрацию создана и ожидает проверки администратором.',
  ]);
}

function app_api_resend_registration_code($pending_token) {
  $pending_token = sanitize_text_field((string) $pending_token);
  $pending = get_transient('app_api_registration_pending_' . $pending_token);

  if (!is_array($pending)) {
    return app_api_err('Сессия регистрации истекла. Заполните форму заново.', 410);
  }

  $sms_code = app_api_generate_registration_sms_code();
  $sms_result = app_api_send_registration_sms($pending['phone'], $sms_code);
  if (is_wp_error($sms_result)) {
    return app_api_err($sms_result->get_error_message(), 502);
  }

  $pending['sms_code_hash'] = wp_hash_password($sms_code);
  $pending['sms_attempts'] = 0;
  set_transient('app_api_registration_pending_' . $pending_token, $pending, 15 * MINUTE_IN_SECONDS);

  return app_api_ok([
    'pending_token' => $pending_token,
    'phone' => $pending['phone'],
    'message' => 'Новый код отправлен по SMS.',
    'expires_in' => 900,
    'resend_in' => 60,
  ]);
}

function app_api_build_user_profile($user) {
  $user_id = (int) $user->ID;
  $first_name = app_api_first_user_meta_value($user_id, ['first_name']);
  $last_name = app_api_first_user_meta_value($user_id, ['last_name']);
  $middle_name = app_api_first_user_meta_value($user_id, ['middle_name', 'patronymic', 'middleName']);

  $full_name_parts = array_filter([$last_name, $first_name, $middle_name], function($part) {
    return trim((string) $part) !== '';
  });

  $full_name = !empty($full_name_parts)
    ? implode(' ', $full_name_parts)
    : trim((string) $user->display_name);

  if ($full_name === '') {
    $full_name = trim((string) $user->user_login);
  }

  return [
    'id' => $user_id,
    'login' => (string) $user->user_login,
    'email' => (string) $user->user_email,
    'display_name' => (string) $user->display_name,
    'full_name' => $full_name,
    'first_name' => $first_name,
    'last_name' => $last_name,
    'middle_name' => $middle_name,
    'branch' => app_api_first_user_meta_value($user_id, ['branch', 'filial', 'branch_name', 'company_branch']),
    'employee_number' => app_api_first_user_meta_value($user_id, ['employee_number', 'personnel_number', 'table_number', 'staff_number', 'employee_id']),
    'union_join_date' => app_api_first_user_meta_value($user_id, ['union_join_date', 'union_entry_date', 'membership_date', 'join_date']),
    'avatar_url' => get_avatar_url($user_id),
    'roles' => $user->roles,
    'is_admin' => user_can($user, 'manage_options')
  ];
}
