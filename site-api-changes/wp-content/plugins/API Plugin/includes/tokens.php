<?php
function app_api_make_access_token($user_id) {
  $header = ['alg' => 'HS256', 'typ' => 'JWT'];
  $payload = [
    'uid' => (int)$user_id,
    'iat' => time(),
    'exp' => time() + app_api_access_ttl_seconds(),
  ];

  $h = app_api_b64url_enc(wp_json_encode($header));
  $p = app_api_b64url_enc(wp_json_encode($payload));
  $data = $h . '.' . $p;

  $sig = hash_hmac('sha256', $data, wp_salt('auth'), true);
  $s = app_api_b64url_enc($sig);

  return $data . '.' . $s;
}

function app_api_verify_access_token($token) {
  if (!is_string($token) || substr_count($token, '.') !== 2) return null;

  [$h, $p, $s] = explode('.', $token, 3);
  $data = $h . '.' . $p;

  $sig_calc = hash_hmac('sha256', $data, wp_salt('auth'), true);
  $sig_in = app_api_b64url_dec($s);
  if (!$sig_in || !hash_equals($sig_calc, $sig_in)) return null;

  $payload_json = app_api_b64url_dec($p);
  $payload = json_decode($payload_json, true);
  if (!is_array($payload) || empty($payload['uid']) || empty($payload['exp'])) return null;
  if (time() > (int)$payload['exp']) return null;

  $user = get_user_by('id', (int)$payload['uid']);
  return $user ?: null;
}

/* =========================
   REFRESH TOKENS (DB)
   ========================= */

function app_api_generate_refresh_token_plain() {
  return bin2hex(random_bytes(32)); // 64 hex chars
}

function app_api_hash_refresh_token($plain) {
  return hash_hmac('sha256', $plain, wp_salt('secure_auth'));
}



function app_api_store_refresh_token($user_id, $plain_token, $device_id = null) {
  global $wpdb;
  $t = app_api_table('app_refresh_tokens');

  $hash = app_api_hash_refresh_token($plain_token);
  $expires_gmt = gmdate('Y-m-d H:i:s', time() + app_api_refresh_ttl_seconds());
  $expires_local = get_date_from_gmt($expires_gmt);

  $ua = isset($_SERVER['HTTP_USER_AGENT']) ? substr((string)$_SERVER['HTTP_USER_AGENT'], 0, 255) : null;
  $device_id = $device_id ? substr((string)$device_id, 0, 64) : null;

  $wpdb->insert($t, [
    'user_id' => (int)$user_id,
    'token_hash' => $hash,
    'expires_at' => $expires_local,
    'revoked' => 0,
    'user_agent' => $ua,
    'device_id' => $device_id,
  ], ['%d','%s','%s','%d','%s','%s']);

  return (int)$wpdb->insert_id;
}

function app_api_find_refresh_row($plain_token) {
  global $wpdb;
  $t = app_api_table('app_refresh_tokens');

  $hash = app_api_hash_refresh_token($plain_token);

  $row = $wpdb->get_row($wpdb->prepare(
    "SELECT * FROM $t WHERE token_hash=%s LIMIT 1",
    $hash
  ), ARRAY_A);

  return $row ?: null;
}

function app_api_revoke_refresh_token_by_id($id) {
  global $wpdb;
  $t = app_api_table('app_refresh_tokens');

  $wpdb->update($t, [
    'revoked' => 1,
    'revoked_at' => current_time('mysql')
  ], [
    'id' => (int)$id
  ], ['%d','%s'], ['%d']);
}
