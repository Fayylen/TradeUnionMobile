<?php
function app_api_table($name) {
  global $wpdb;
  return $wpdb->prefix . $name;
}

function app_api_int($v, $default = 0) {
  return (is_numeric($v) ? (int)$v : $default);
}

function app_api_str($v, $max = 5000) {
  $v = is_string($v) ? trim($v) : '';
  if (mb_strlen($v) > $max) $v = mb_substr($v, 0, $max);
  return $v;
}

function app_api_pagination(WP_REST_Request $r) {
  $page = max(1, app_api_int($r->get_param('page'), 1));
  $per  = max(1, min(50, app_api_int($r->get_param('per_page'), 20)));
  $offset = ($page - 1) * $per;
  return [$page, $per, $offset];
}

function app_api_table_exists($table) {
  global $wpdb;
  return $wpdb->get_var($wpdb->prepare('SHOW TABLES LIKE %s', $table)) === $table;
}

function app_api_b64url_enc($s) {
  return rtrim(strtr(base64_encode($s), '+/', '-_'), '=');
}
function app_api_b64url_dec($s) {
  $s = strtr($s, '-_', '+/');
  return base64_decode($s);
}
