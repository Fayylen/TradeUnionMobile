<?php
function app_api_generate_ticket_code() {
  $raw = wp_generate_uuid4() . '|' . microtime(true);
  $code = hash_hmac('sha256', $raw, wp_salt('auth'));
  return substr($code, 0, 32);
}

function app_api_ticket_buy(WP_REST_Request $r) {
  global $wpdb;

  $event_id = (int)$r['id'];
  $user_id = get_current_user_id();
  if (!$user_id) return app_api_err('UNAUTHORIZED', 401);

  $te = app_api_table('app_events');
  $tt = app_api_table('app_event_tickets');

  $event = $wpdb->get_row($wpdb->prepare(
    "SELECT ID_event, Capacity, Status FROM $te WHERE ID_event=%d LIMIT 1",
    $event_id
  ), ARRAY_A);

  if (!$event) return app_api_err('EVENT_NOT_FOUND', 404);
  if ((int)$event['Status'] !== 1) return app_api_err('EVENT_INACTIVE', 403);

  $sold = (int)$wpdb->get_var($wpdb->prepare(
    "SELECT COUNT(*) FROM $tt WHERE ID_event_FK=%d AND Status=1",
    $event_id
  ));
  if ($sold >= (int)$event['Capacity']) return app_api_err('SOLD_OUT', 409);

  $ticket_code = app_api_generate_ticket_code();
  $qr_payload = 'TICKET:' . $ticket_code;


  $ok = $wpdb->insert($tt, [
    'ID_event_FK' => $event_id,
    'wp_user_id' => $user_id,
    'ticket_code' => $ticket_code,
    'qr_payload' => $qr_payload,
    'PurchasedAt' => current_time('mysql'),
    'Status' => 1,
    'IsUsed' => 0,
    'UsedAt' => null,
  ], ['%d','%d','%s','%s','%s','%d','%d','%s']);

  if (!$ok) return app_api_err('DB_INSERT_FAILED', 500);

  return app_api_ok([
    'ticket_id' => (int)$wpdb->insert_id,
    'ticket_code' => $ticket_code,
    'qr_payload' => $qr_payload
  ], 201);
}

function app_api_ticket_validate(WP_REST_Request $r) {
  global $wpdb;

  $ticket_code = app_api_str($r->get_param('ticket_code'), 64);
  $mark_used = (bool)$r->get_param('mark_used');

  if ($ticket_code === '') return app_api_err('TICKET_CODE_REQUIRED', 422);

  $tt = app_api_table('app_event_tickets');

  $row = $wpdb->get_row($wpdb->prepare(
    "SELECT ID_ticket, ID_event_FK, wp_user_id, Status, IsUsed
     FROM $tt WHERE ticket_code=%s LIMIT 1",
    $ticket_code
  ), ARRAY_A);

  if (!$row) return app_api_err('NOT_FOUND', 404);
  if ((int)$row['Status'] !== 1) return app_api_err('INACTIVE', 403);
  if ((int)$row['IsUsed'] === 1) return app_api_err('ALREADY_USED', 409);

  if ($mark_used) {
    $wpdb->update($tt, [
      'IsUsed' => 1,
      'UsedAt' => current_time('mysql')
    ], [
      'ID_ticket' => (int)$row['ID_ticket']
    ], ['%d','%s'], ['%d']);
  }

  return app_api_ok([
    'valid' => true,
    'ticket_id' => (int)$row['ID_ticket'],
    'event_id' => (int)$row['ID_event_FK'],
    'user_id' => (int)$row['wp_user_id'],
    'marked_used' => $mark_used ? true : false
  ]);
}
