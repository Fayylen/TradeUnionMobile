<?php
function app_api_activity_tables_exist() {
  return app_api_table_exists(app_api_table('app_activity_items'))
    && app_api_table_exists(app_api_table('app_activity_blocks'));
}

function app_api_activity_missing_response() {
  return app_api_err('ACTIVITY_TABLES_NOT_FOUND', 500, [
    'message' => 'Activity tables are missing.',
  ]);
}

function app_api_activity_normalize_item($row) {
  return [
    'id' => (int)$row['id'],
    'title' => (string)$row['title'],
    'slug' => (string)$row['slug'],
    'description' => $row['description'],
    'card_is_tall' => ((int)$row['card_is_tall']) === 1,
    'sort_order' => (int)$row['sort_order'],
    'status' => (int)$row['status'],
    'created_at' => $row['created_at'],
    'updated_at' => $row['updated_at'],
  ];
}

function app_api_activity_normalize_block($row) {
  return [
    'id' => (int)$row['id'],
    'item_id' => (int)$row['item_id'],
    'block_type' => (string)$row['block_type'],
    'title' => $row['title'],
    'content' => $row['content'],
    'media_url' => $row['media_url'],
    'media_attachment_id' => $row['media_attachment_id'] === null ? null : (int)$row['media_attachment_id'],
    'media_file_name' => $row['media_file_name'],
    'sort_order' => (int)$row['sort_order'],
    'created_at' => $row['created_at'],
  ];
}

function app_api_activity_blocks_for_item($item_id) {
  global $wpdb;

  $blocks_table = app_api_table('app_activity_blocks');
  $rows = $wpdb->get_results($wpdb->prepare(
    "SELECT id, item_id, block_type, title, content, media_url, media_attachment_id,
            media_file_name, sort_order, created_at
     FROM $blocks_table
     WHERE item_id=%d
     ORDER BY sort_order ASC, id ASC",
    (int)$item_id
  ), ARRAY_A);

  return array_map('app_api_activity_normalize_block', $rows ?: []);
}

function app_api_activity_list(WP_REST_Request $r) {
  global $wpdb;

  if (!app_api_activity_tables_exist()) {
    return app_api_activity_missing_response();
  }

  [$page, $per, $offset] = app_api_pagination($r);
  $status = $r->get_param('status');
  $status = ($status === null) ? 1 : app_api_int($status, 1);
  $include_blocks = filter_var($r->get_param('include_blocks'), FILTER_VALIDATE_BOOLEAN);

  $items_table = app_api_table('app_activity_items');
  $rows = $wpdb->get_results($wpdb->prepare(
    "SELECT id, title, slug, description, card_is_tall, sort_order, status, created_at, updated_at
     FROM $items_table
     WHERE status=%d
     ORDER BY sort_order ASC, id ASC
     LIMIT %d OFFSET %d",
    $status,
    $per,
    $offset
  ), ARRAY_A);

  $total = (int)$wpdb->get_var($wpdb->prepare(
    "SELECT COUNT(*) FROM $items_table WHERE status=%d",
    $status
  ));

  $items = array_map('app_api_activity_normalize_item', $rows ?: []);

  if ($include_blocks) {
    foreach ($items as &$item) {
      $item['blocks'] = app_api_activity_blocks_for_item($item['id']);
    }
    unset($item);
  }

  return app_api_ok([
    'page' => $page,
    'per_page' => $per,
    'total' => $total,
    'items' => $items,
  ]);
}

function app_api_activity_get(WP_REST_Request $r) {
  global $wpdb;

  if (!app_api_activity_tables_exist()) {
    return app_api_activity_missing_response();
  }

  $key = rawurldecode((string)$r['key']);
  $items_table = app_api_table('app_activity_items');

  if (ctype_digit($key)) {
    $row = $wpdb->get_row($wpdb->prepare(
      "SELECT id, title, slug, description, card_is_tall, sort_order, status, created_at, updated_at
       FROM $items_table
       WHERE id=%d AND status=1
       LIMIT 1",
      (int)$key
    ), ARRAY_A);
  } else {
    $row = $wpdb->get_row($wpdb->prepare(
      "SELECT id, title, slug, description, card_is_tall, sort_order, status, created_at, updated_at
       FROM $items_table
       WHERE slug=%s AND status=1
       LIMIT 1",
      $key
    ), ARRAY_A);
  }

  if (!$row) {
    return app_api_err('ACTIVITY_NOT_FOUND', 404);
  }

  $item = app_api_activity_normalize_item($row);
  $item['blocks'] = app_api_activity_blocks_for_item($item['id']);

  return app_api_ok($item);
}
