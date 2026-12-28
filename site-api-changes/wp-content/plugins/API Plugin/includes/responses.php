<?php
function app_api_ok($data, $code = 200) {
  return new WP_REST_Response(['ok' => true, 'data' => $data], $code);
}
function app_api_err($message, $code = 400, $extra = []) {
  return new WP_REST_Response(array_merge(['ok' => false, 'error' => $message], $extra), $code);
}
