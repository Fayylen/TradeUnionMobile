<?php
add_action('rest_api_init', function () {

  /* -------- AUTH -------- */

  register_rest_route('app/v1', '/auth/register/captcha', [
    'methods' => 'GET',
    'permission_callback' => '__return_true',
    'callback' => function() {
      return app_api_ok(app_api_make_registration_captcha());
    }
  ]);

  register_rest_route('app/v1', '/auth/register/start', [
    'methods' => 'POST',
    'permission_callback' => '__return_true',
    'callback' => function(WP_REST_Request $r) {
      return app_api_start_registration_request(
        $r->get_param('full_name'),
        $r->get_param('employee_number'),
        $r->get_param('phone'),
        $r->get_param('captcha_answer'),
        $r->get_param('captcha_token')
      );
    }
  ]);

  register_rest_route('app/v1', '/auth/register/verify', [
    'methods' => 'POST',
    'permission_callback' => '__return_true',
    'callback' => function(WP_REST_Request $r) {
      return app_api_verify_registration_request(
        $r->get_param('pending_token'),
        $r->get_param('sms_code')
      );
    }
  ]);

  register_rest_route('app/v1', '/auth/register/resend', [
    'methods' => 'POST',
    'permission_callback' => '__return_true',
    'callback' => function(WP_REST_Request $r) {
      return app_api_resend_registration_code($r->get_param('pending_token'));
    }
  ]);

  register_rest_route('app/v1', '/auth/register', [
    'methods' => 'POST',
    'permission_callback' => '__return_true',
    'callback' => function(WP_REST_Request $r) {

      $login = sanitize_user((string)$r->get_param('login'));
      $email = sanitize_email((string)$r->get_param('email'));
      $pass  = (string)$r->get_param('password');
      $device_id = (string)$r->get_param('device_id');

      if (!$login || !$email || !$pass) return app_api_err('LOGIN_EMAIL_PASSWORD_REQUIRED', 422);
      if (username_exists($login)) return app_api_err('LOGIN_EXISTS', 409);
      if (email_exists($email)) return app_api_err('EMAIL_EXISTS', 409);

      $uid = wp_create_user($login, $pass, $email);
      if (is_wp_error($uid)) return app_api_err('REGISTER_FAILED', 400, ['details' => $uid->get_error_message()]);

      $u = new WP_User($uid);
      $u->set_role('subscriber');

      $access = app_api_make_access_token($uid);
      $refresh_plain = app_api_generate_refresh_token_plain();
      app_api_store_refresh_token($uid, $refresh_plain, $device_id);

      return app_api_ok([
        'user' => [
          'id' => (int)$uid,
          'login' => $login,
          'email' => $email,
          'roles' => ['subscriber'],
          'is_admin' => false
        ],
        'tokens' => [
          'access_token' => $access,
          'access_expires_in' => app_api_access_ttl_seconds(),
          'refresh_token' => $refresh_plain,
          'refresh_expires_in' => app_api_refresh_ttl_seconds()
        ]
      ], 201);
    }
  ]);


  register_rest_route('app/v1', '/auth/login', [
    'methods' => 'POST',
    'permission_callback' => '__return_true',
    'callback' => function(WP_REST_Request $r) {

      $phone = (string)$r->get_param('phone');
      $employee_number = (string)$r->get_param('employee_number');
      $device_id = (string)$r->get_param('device_id');

      if (!$phone || !$employee_number) return app_api_err('PHONE_EMPLOYEE_NUMBER_REQUIRED', 422);

      $user = app_api_find_user_by_phone_and_employee_number($phone, $employee_number);
      if (!$user) return app_api_err('INVALID_CREDENTIALS', 401);
      if (get_user_meta($user->ID, 'registration_status', true) === 'pending') {
        return app_api_err('Заявка на регистрацию ожидает проверки администратором', 403);
      }

      $access = app_api_make_access_token($user->ID);
      $refresh_plain = app_api_generate_refresh_token_plain();
      app_api_store_refresh_token($user->ID, $refresh_plain, $device_id);

      return app_api_ok([
        'user' => [
          'id' => (int)$user->ID,
          'login' => $user->user_login,
          'email' => $user->user_email,
          'roles' => $user->roles,
          'is_admin' => user_can($user, 'manage_options')
        ],
        'tokens' => [
          'access_token' => $access,
          'access_expires_in' => app_api_access_ttl_seconds(),
          'refresh_token' => $refresh_plain,
          'refresh_expires_in' => app_api_refresh_ttl_seconds()
        ]
      ]);
    }
  ]);

  register_rest_route('app/v1', '/auth/refresh', [
    'methods' => 'POST',
    'permission_callback' => '__return_true',
    'callback' => function(WP_REST_Request $r) {

      $refresh_plain = (string)$r->get_param('refresh_token');
      $device_id = (string)$r->get_param('device_id');

      if (!$refresh_plain) return app_api_err('REFRESH_TOKEN_REQUIRED', 422);

      $row = app_api_find_refresh_row($refresh_plain);
      if (!$row) return app_api_err('REFRESH_NOT_FOUND', 401);
      if ((int)$row['revoked'] === 1) return app_api_err('REFRESH_REVOKED', 401);

      $expires_ts = strtotime((string)$row['expires_at']);
      if ($expires_ts !== false && time() > $expires_ts) {
        app_api_revoke_refresh_token_by_id((int)$row['id']);
        return app_api_err('REFRESH_EXPIRED', 401);
      }

      $user = get_user_by('id', (int)$row['user_id']);
      if (!$user) {
        app_api_revoke_refresh_token_by_id((int)$row['id']);
        return app_api_err('USER_NOT_FOUND', 401);
      }

      // Rotation: revoke old refresh, issue new refresh + new access
      app_api_revoke_refresh_token_by_id((int)$row['id']);

      $access = app_api_make_access_token($user->ID);
      $new_refresh = app_api_generate_refresh_token_plain();
      app_api_store_refresh_token($user->ID, $new_refresh, $device_id);

      return app_api_ok([
        'tokens' => [
          'access_token' => $access,
          'access_expires_in' => app_api_access_ttl_seconds(),
          'refresh_token' => $new_refresh,
          'refresh_expires_in' => app_api_refresh_ttl_seconds()
        ]
      ]);
    }
  ]);

  register_rest_route('app/v1', '/auth/logout', [
    'methods' => 'POST',
    'permission_callback' => '__return_true',
    'callback' => function(WP_REST_Request $r) {
      $refresh_plain = (string)$r->get_param('refresh_token');
      if (!$refresh_plain) return app_api_err('REFRESH_TOKEN_REQUIRED', 422);

      $row = app_api_find_refresh_row($refresh_plain);
      if ($row) app_api_revoke_refresh_token_by_id((int)$row['id']);

      return app_api_ok(['revoked' => true]);
    }
  ]);

  register_rest_route('app/v1', '/auth/me', [
    'methods' => 'GET',
    'permission_callback' => 'app_api_perm_logged_in',
    'callback' => function() {
      $user = wp_get_current_user();
      if (!$user || !$user->ID) return app_api_err('UNAUTHORIZED', 401);

      return app_api_ok(app_api_build_user_profile($user));
    }
  ]);

  /* -------- APPEALS -------- */

  register_rest_route('app/v1', '/appeals/types', [
    [
      'methods' => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_appeal_types_list',
    ],
  ]);

  register_rest_route('app/v1', '/appeals', [
    [
      'methods' => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_appeals_list',
    ],
    [
      'methods' => 'POST',
      'permission_callback' => '__return_true',
      'callback' => 'app_api_appeals_create',
    ],
  ]);

  register_rest_route('app/v1', '/appeals/(?P<id>\d+)', [
    [
      'methods' => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_appeals_get',
    ],
  ]);

  /* -------- NEWS -------- */


  register_rest_route('app/v1', '/news', [
    [
      'methods'  => 'GET',
      'permission_callback' => '__return_true',
      'callback' => 'app_api_news_list',
    ],
    [
      'methods'  => 'POST',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_news_create',
    ],
  ]);

  register_rest_route('app/v1', '/news/(?P<id>\d+)', [
    [
      'methods'  => 'GET',
      'permission_callback' => '__return_true',
      'callback' => 'app_api_news_get',
    ],
    [
      'methods'  => 'PUT',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_news_update',
    ],
    [
      'methods'  => 'DELETE',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_news_delete',
    ],
  ]);

  register_rest_route('app/v1', '/news/(?P<id>\d+)/photos', [
    [
      'methods' => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_news_photos_list',
    ],
    [
      'methods' => 'POST',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_news_photo_add',
    ],
  ]);

  register_rest_route('app/v1', '/news/photos/(?P<photo_id>\d+)', [
    [
      'methods' => 'DELETE',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_news_photo_delete',
    ],
  ]);

  /* -------- KB -------- */

  register_rest_route('app/v1', '/kb', [
    [
      'methods'  => 'GET',
      'permission_callback' => '__return_true',
      'callback' => 'app_api_kb_list',
    ],
    [
      'methods'  => 'POST',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_kb_create',
    ],
  ]);

  register_rest_route('app/v1', '/kb/(?P<id>\d+)', [
    [
      'methods'  => 'GET',
      'permission_callback' => '__return_true',
      'callback' => 'app_api_kb_get',
    ],
    [
      'methods'  => 'PUT',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_kb_update',
    ],
    [
      'methods'  => 'DELETE',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_kb_delete',
    ],
  ]);

  register_rest_route('app/v1', '/kb/(?P<id>\d+)/photos', [
    [
      'methods' => 'GET',
      'permission_callback' => '__return_true',
      'callback' => 'app_api_kb_photos_list',
    ],
    [
      'methods' => 'POST',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_kb_photo_add',
    ],
  ]);

  register_rest_route('app/v1', '/kb/photos/(?P<photo_id>\d+)', [
    [
      'methods' => 'DELETE',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_kb_photo_delete',
    ],
  ]);

  /* -------- ACTIVITY -------- */

  register_rest_route('app/v1', '/activity', [
    [
      'methods' => 'GET',
      'permission_callback' => '__return_true',
      'callback' => 'app_api_activity_list',
    ],
  ]);

  register_rest_route('app/v1', '/activity/(?P<key>[^/]+)', [
    [
      'methods' => 'GET',
      'permission_callback' => '__return_true',
      'callback' => 'app_api_activity_get',
    ],
  ]);

  /* -------- EVENTS -------- */

  register_rest_route('app/v1', '/events', [
    [
      'methods'  => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_events_list',
    ],
    [
      'methods'  => 'POST',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_events_create',
    ],
  ]);

  register_rest_route('app/v1', '/events/(?P<id>\d+)', [
    [
      'methods'  => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_events_get',
    ],
    [
      'methods'  => 'PUT',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_events_update',
    ],
    [
      'methods'  => 'DELETE',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_events_delete',
    ],
  ]);

  /* -------- PREFERENCES -------- */

  register_rest_route('app/v1', '/preferences/categories', [
    [
      'methods'  => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_pref_categories_list',
    ],
  ]);

  register_rest_route('app/v1', '/events/(?P<id>\d+)/booking-options', [
    [
      'methods'  => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_event_booking_options',
    ],
  ]);

  register_rest_route('app/v1', '/events/(?P<id>\d+)/bookings', [
    [
      'methods'  => 'POST',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_event_create_booking',
    ],
  ]);

  register_rest_route('app/v1', '/events/(?P<id>\d+)/seat-reservations', [
    [
      'methods'  => 'POST',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_event_reserve_seat',
    ],
  ]);

  register_rest_route('app/v1', '/preferences', [
    [
      'methods'  => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_preferences_list',
    ],
  ]);

  /* -------- TICKETS -------- */

  // Buy ticket (logged-in user)
  register_rest_route('app/v1', '/events/(?P<id>\d+)/buy', [
    [
      'methods'  => 'POST',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_ticket_buy',
    ],
  ]);


  // Validate ticket (admin / scanner app)
  register_rest_route('app/v1', '/tickets/validate', [
    [
      'methods'  => 'POST',
      'permission_callback' => 'app_api_perm_admin',
      'callback' => 'app_api_ticket_validate',
    ],
  ]);

  register_rest_route('app/v1', '/bookings', [
    [
      'methods'  => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_bookings_list',
    ],
  ]);

  register_rest_route('app/v1', '/bookings/(?P<id>\d+)', [
    [
      'methods'  => 'GET',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_booking_get',
    ],
  ]);

  register_rest_route('app/v1', '/bookings/(?P<id>\d+)/cancel', [
    [
      'methods'  => 'POST',
      'permission_callback' => 'app_api_perm_logged_in',
      'callback' => 'app_api_booking_cancel',
    ],
  ]);
});
