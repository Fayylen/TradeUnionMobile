<?php
function app_api_events_list(WP_REST_Request $r) {
  global $wpdb;
  [$page, $per, $offset] = app_api_pagination($r);

  $status = $r->get_param('status');
  $status = ($status === null) ? null : app_api_int($status);

  $t = app_api_table('app_events');
  $select = app_api_event_select_clause($t, [
    'ID_event', 'Name', 'Slug', 'CategorySlug', 'EventDate', 'EndDate', 'Place', 'City',
    'VenueName', 'VenueAddress', 'MeetingPoint', 'ShortDescription', 'FullDescription',
    'ExternalPhoto', 'BannerPhoto', 'Capacity', 'TicketPrice', 'BookingType', 'HallID',
    'HallSnapshotJson', 'Featured', 'SortOrder', 'MaxTicketsPerUser', 'Status', 'CreatedAt',
    'PublicBookingStartsAt', 'TicketLimitRulesJson'
  ]);

  if ($status === null) {
    $items = $wpdb->get_results($wpdb->prepare(
      "$select ORDER BY EventDate DESC LIMIT %d OFFSET %d",
      $per,
      $offset
    ), ARRAY_A);
    $total = (int)$wpdb->get_var("SELECT COUNT(*) FROM $t");
  } else {
    $items = $wpdb->get_results($wpdb->prepare(
      "$select WHERE Status=%d ORDER BY EventDate DESC LIMIT %d OFFSET %d",
      $status,
      $per,
      $offset
    ), ARRAY_A);
    $total = (int)$wpdb->get_var($wpdb->prepare("SELECT COUNT(*) FROM $t WHERE Status=%d", $status));
  }

  foreach ($items as &$item) {
    $item = app_api_build_event_payload($item);
  }
  unset($item);

  return app_api_ok([
    'page' => $page,
    'per_page' => $per,
    'total' => $total,
    'items' => $items,
  ]);
}

function app_api_events_get(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];

  $t = app_api_table('app_events');
  $select = app_api_event_select_clause($t, [
    'ID_event', 'Name', 'Slug', 'CategorySlug', 'EventDate', 'EndDate', 'Place', 'City',
    'VenueName', 'VenueAddress', 'MeetingPoint', 'ShortDescription', 'FullDescription',
    'ExternalPhoto', 'BannerPhoto', 'Capacity', 'TicketPrice', 'BookingType', 'HallID',
    'HallSnapshotJson', 'Featured', 'SortOrder', 'MaxTicketsPerUser', 'Status', 'CreatedAt',
    'PublicBookingStartsAt', 'TicketLimitRulesJson'
  ]);
  $row = $wpdb->get_row($wpdb->prepare(
    "$select WHERE ID_event=%d LIMIT 1",
    $id
  ), ARRAY_A);

  if (!$row) return app_api_err('EVENT_NOT_FOUND', 404);

  return app_api_ok(app_api_build_event_payload($row, true));
}

function app_api_generate_booking_code() {
  $raw = 'BOOKING|' . wp_generate_uuid4() . '|' . microtime(true);
  return strtoupper(substr(hash_hmac('sha256', $raw, wp_salt('nonce')), 0, 12));
}

function app_api_get_event_row($event_id) {
  global $wpdb;
  $table = app_api_table('app_events');
  $select = app_api_event_select_clause($table, [
    'ID_event', 'Name', 'Slug', 'CategorySlug', 'EventDate', 'EndDate', 'Place', 'City',
    'VenueName', 'VenueAddress', 'MeetingPoint', 'ShortDescription', 'FullDescription',
    'ExternalPhoto', 'BannerPhoto', 'Capacity', 'TicketPrice', 'BookingType', 'HallID',
    'HallSnapshotJson', 'Featured', 'SortOrder', 'MaxTicketsPerUser', 'Status', 'CreatedAt',
    'PublicBookingStartsAt', 'TicketLimitRulesJson'
  ]);

  return $wpdb->get_row($wpdb->prepare(
    "$select WHERE ID_event=%d LIMIT 1",
    (int) $event_id
  ), ARRAY_A);
}

function app_api_table_columns($table) {
  global $wpdb;
  static $cache = [];

  if (isset($cache[$table])) {
    return $cache[$table];
  }

  $columns = $wpdb->get_col("SHOW COLUMNS FROM $table", 0);
  $cache[$table] = is_array($columns) ? $columns : [];
  return $cache[$table];
}

function app_api_table_has_column($table, $column) {
  return in_array($column, app_api_table_columns($table), true);
}

function app_api_seat_reservation_user_column($table) {
  if (app_api_table_has_column($table, 'user_id')) {
    return 'user_id';
  }
  if (app_api_table_has_column($table, 'reserved_for_user_id')) {
    return 'reserved_for_user_id';
  }
  return null;
}

function app_api_event_select_clause($table, array $fields) {
  $nullable_missing = ['PublicBookingStartsAt', 'TicketLimitRulesJson', 'HallSnapshotJson'];
  $parts = [];

  foreach ($fields as $field) {
    if (in_array($field, $nullable_missing, true) && !app_api_table_has_column($table, $field)) {
      $parts[] = "NULL AS $field";
      continue;
    }
    $parts[] = $field;
  }

  return 'SELECT ' . implode(', ', $parts) . " FROM $table";
}

function app_api_event_booking_mode($event_row) {
  $booking_type = strtolower(trim((string) ($event_row['BookingType'] ?? '')));
  if ($booking_type === 'seat') {
    return 'seat';
  }
  if (strpos($booking_type, 'request') !== false) {
    return 'application';
  }
  return 'booking';
}

function app_api_event_action_label($event_row) {
  $mode = app_api_event_booking_mode($event_row);
  if ($mode === 'application') {
    return 'Подать заявку';
  }
  if ($mode === 'seat') {
    return 'Забронировать';
  }
  return 'Записаться';
}

function app_api_event_public_booking_starts_at($event_row) {
  $value = trim((string) ($event_row['PublicBookingStartsAt'] ?? ''));
  if ($value === '' || $value === '0000-00-00 00:00:00') {
    return null;
  }
  return $value;
}

function app_api_event_registration_status($event_row) {
  if ((int) ($event_row['Status'] ?? 0) !== 1) {
    return 'inactive';
  }

  $starts_at = app_api_event_public_booking_starts_at($event_row);
  if (app_api_event_booking_mode($event_row) !== 'application' && $starts_at) {
    $starts_ts = strtotime($starts_at);
    if ($starts_ts && $starts_ts > current_time('timestamp')) {
      return 'scheduled';
    }
  }

  return 'open';
}

function app_api_event_family_option_label($count) {
  $count = max(1, (int) $count);
  if ($count === 1) {
    return '1 место';
  }
  return 'Семья +' . ($count - 1);
}

function app_api_build_event_payload($event_row, $include_availability = false) {
  $payload = $event_row;
  $payload['images'] = app_api_event_images(
    (int) $event_row['ID_event'],
    $event_row['ExternalPhoto'] ?? null,
    $event_row['BannerPhoto'] ?? null
  );
  $payload['booking_mode'] = app_api_event_booking_mode($event_row);
  $payload['action_label'] = app_api_event_action_label($event_row);
  $payload['registration_status'] = app_api_event_registration_status($event_row);
  $payload['public_booking_starts_at'] = app_api_event_public_booking_starts_at($event_row);

  if ($include_availability) {
    global $wpdb;
    $tickets_table = app_api_table('app_event_tickets');
    $sold = (int) $wpdb->get_var($wpdb->prepare(
      "SELECT COUNT(*) FROM $tickets_table WHERE ID_event_FK=%d AND Status=1",
      (int) $event_row['ID_event']
    ));
    $payload['sold'] = $sold;
    $payload['available'] = max(0, (int) $event_row['Capacity'] - $sold);
  }

  return $payload;
}

function app_api_get_event_hall($hall_id) {
  global $wpdb;
  $table = app_api_table('app_event_halls');

  return $wpdb->get_row($wpdb->prepare(
    "SELECT id, name, hall_type, screen_label, rows_count, seats_per_row, hidden_cells, disabled_cells, sofa_cells, schema_json
     FROM $table WHERE id=%d LIMIT 1",
    (int) $hall_id
  ), ARRAY_A);
}

function app_api_parse_cell_set($raw_value) {
  $items = [];

  if (is_array($raw_value)) {
    $items = $raw_value;
  } else {
    $string_value = trim((string) $raw_value);
    if ($string_value !== '') {
      $items = explode(',', $string_value);
    }
  }

  $result = [];
  foreach ($items as $item) {
    $cell = trim((string) $item);
    if ($cell !== '') {
      $result[$cell] = true;
    }
  }

  return $result;
}

function app_api_get_hall_layout($hall_row) {
  $schema = json_decode((string) ($hall_row['schema_json'] ?? ''), true);
  if (!is_array($schema)) {
    $schema = [];
  }

  $rows_count = (int) ($schema['rows_count'] ?? $hall_row['rows_count'] ?? 0);
  $seats_per_row = (int) ($schema['seats_per_row'] ?? $hall_row['seats_per_row'] ?? 0);
  $screen_label = trim((string) ($schema['screen_label'] ?? $hall_row['screen_label'] ?? 'Экран'));

  return [
    'screen_label' => $screen_label !== '' ? $screen_label : 'Экран',
    'rows_count' => $rows_count,
    'seats_per_row' => $seats_per_row,
    'hidden_cells' => app_api_parse_cell_set($schema['hidden_cells'] ?? ($hall_row['hidden_cells'] ?? '')),
    'disabled_cells' => app_api_parse_cell_set($schema['disabled_cells'] ?? ($hall_row['disabled_cells'] ?? '')),
    'sofa_cells' => app_api_parse_cell_set($schema['sofa_cells'] ?? ($hall_row['sofa_cells'] ?? '')),
    'blocks' => app_api_normalize_hall_blocks($schema, $hall_row),
  ];
}

function app_api_normalize_hall_blocks($schema, $hall_row) {
  $blocks = [];
  if (is_array($schema) && !empty($schema['blocks']) && is_array($schema['blocks'])) {
    $blocks = $schema['blocks'];
  }

  if (empty($blocks)) {
    $blocks = [[
      'title' => 'Зал',
      'slug' => 'main',
      'block_type' => $hall_row['hall_type'] ?? 'hall',
      'placement' => 'main_center',
      'rows_count' => (int) ($hall_row['rows_count'] ?? 0),
      'seats_per_row' => (int) ($hall_row['seats_per_row'] ?? 0),
      'aisles_after' => $hall_row['aisles_after'] ?? '',
      'row_aisles_after' => [],
      'hidden_cells' => $hall_row['hidden_cells'] ?? '',
      'disabled_cells' => $hall_row['disabled_cells'] ?? '',
      'sofa_cells' => $hall_row['sofa_cells'] ?? '',
      'sort_order' => 0,
    ]];
  }

  $result = [];
  foreach ($blocks as $index => $block) {
    if (!is_array($block)) {
      continue;
    }
    $slug = trim((string) ($block['slug'] ?? ''));
    if ($slug === '') {
      $slug = 'main';
    }
    $result[] = [
      'title' => trim((string) ($block['title'] ?? 'Зал')) ?: 'Зал',
      'slug' => $slug,
      'block_type' => trim((string) ($block['block_type'] ?? ($hall_row['hall_type'] ?? 'hall'))) ?: 'hall',
      'placement' => trim((string) ($block['placement'] ?? 'main_center')) ?: 'main_center',
      'rows_count' => (int) ($block['rows_count'] ?? 0),
      'seats_per_row' => (int) ($block['seats_per_row'] ?? 0),
      'aisles_after' => app_api_parse_cell_set($block['aisles_after'] ?? ''),
      'row_aisles_after' => app_api_parse_cell_set($block['row_aisles_after'] ?? ''),
      'hidden_cells' => app_api_parse_cell_set($block['hidden_cells'] ?? ''),
      'disabled_cells' => app_api_parse_cell_set($block['disabled_cells'] ?? ''),
      'sofa_cells' => app_api_parse_cell_set($block['sofa_cells'] ?? ''),
      'sort_order' => (int) ($block['sort_order'] ?? $index),
    ];
  }

  usort($result, function($a, $b) {
    return ($a['sort_order'] <=> $b['sort_order']) ?: strcmp($a['slug'], $b['slug']);
  });

  return $result;
}

function app_api_extract_block_slug_from_seat_key($seat_key) {
  $seat_key = trim((string) $seat_key);
  if (preg_match('/^(.+)-r\d+-s\d+$/', $seat_key, $matches)) {
    $slug = trim((string) $matches[1]);
    return $slug !== '' ? $slug : 'main';
  }
  return 'main';
}

function app_api_normalize_seat_key($seat_key, $row_no, $seat_no, $fallback_block_slug = 'main') {
  $seat_key = trim((string) $seat_key);
  $fallback_block_slug = trim((string) $fallback_block_slug);
  if ($fallback_block_slug === '') {
    $fallback_block_slug = 'main';
  }

  if ($seat_key === '' && (int) $row_no > 0 && (int) $seat_no > 0) {
    return $fallback_block_slug . '-r' . (int) $row_no . '-s' . (int) $seat_no;
  }
  if (preg_match('/^-?r(\d+)-s(\d+)$/', $seat_key, $matches)) {
    return 'main-r' . (int) $matches[1] . '-s' . (int) $matches[2];
  }
  if (preg_match('/^(\d+)-(\d+)$/', $seat_key, $matches)) {
    return 'main-r' . (int) $matches[1] . '-s' . (int) $matches[2];
  }
  return $seat_key;
}

function app_api_cleanup_expired_seat_reservations() {
  global $wpdb;
  $reservations_table = app_api_table('app_event_seat_reservations');
  if ($wpdb->get_var("SHOW TABLES LIKE '{$reservations_table}'") !== $reservations_table) {
    return;
  }

  $wpdb->query($wpdb->prepare(
    "UPDATE $reservations_table
     SET status='expired', updated_at=%s
     WHERE status='active' AND expires_at < %s",
    current_time('mysql'),
    current_time('mysql')
  ));
}

function app_api_get_event_reserved_seat_keys($event_id, $ignore_reservation_user_id = 0) {
  global $wpdb;

  app_api_cleanup_expired_seat_reservations();

  $booking_seats_table = app_api_table('app_event_booking_seats');
  $bookings_table = app_api_table('app_event_bookings');
  $reservations_table = app_api_table('app_event_seat_reservations');

  $items = $wpdb->get_col($wpdb->prepare(
    "SELECT bs.seat_key
     FROM $booking_seats_table bs
     INNER JOIN $bookings_table b ON b.id = bs.booking_id
     WHERE bs.event_id=%d
       AND b.status IN ('pending', 'confirmed')
       AND bs.seat_key IS NOT NULL
       AND bs.seat_key <> ''",
    (int) $event_id
  ));

  $result = [];
  foreach ($items as $item) {
    $seat_key = trim((string) $item);
    if ($seat_key !== '') {
      $result[$seat_key] = true;
      $result[app_api_normalize_seat_key($seat_key, 0, 0, 'main')] = true;
    }
  }

  if ($wpdb->get_var("SHOW TABLES LIKE '{$reservations_table}'") === $reservations_table) {
    $reservation_user_column = app_api_seat_reservation_user_column($reservations_table);
    if ($reservation_user_column !== null) {
      $reservation_items = $wpdb->get_col($wpdb->prepare(
        "SELECT seat_key
         FROM $reservations_table
         WHERE event_id=%d
           AND status='active'
           AND `$reservation_user_column`<>%d
           AND seat_key IS NOT NULL
           AND seat_key <> ''
           AND (expires_at IS NULL OR expires_at >= %s)",
        (int) $event_id,
        (int) $ignore_reservation_user_id,
        current_time('mysql')
      ));
    } else {
      $reservation_items = [];
    }

    foreach ($reservation_items as $item) {
      $seat_key = trim((string) $item);
      if ($seat_key !== '') {
        $result[$seat_key] = true;
        $result[app_api_normalize_seat_key($seat_key, 0, 0, 'main')] = true;
      }
    }
  }

  return $result;
}

function app_api_get_hall_seat_rows($hall_id) {
  global $wpdb;
  $table = app_api_table('app_event_hall_seats');

  return $wpdb->get_results($wpdb->prepare(
    "SELECT id, hall_id, row_no, row_label, seat_no, seat_label, seat_type, is_active, sort_order, seat_key, seat_variant, seat_group
     FROM $table
     WHERE hall_id=%d
     ORDER BY row_no ASC, seat_no ASC",
    (int) $hall_id
  ), ARRAY_A);
}

function app_api_build_event_seat_map($event_row, $ignore_reservation_user_id = 0) {
  $hall_id = (int) ($event_row['HallID'] ?? 0);
  if ($hall_id <= 0) {
    return null;
  }

  $hall_row = app_api_get_event_hall($hall_id);
  if (!$hall_row) {
    return null;
  }

  $layout = app_api_get_hall_layout($hall_row);
  $snapshot = json_decode((string) ($event_row['HallSnapshotJson'] ?? ''), true);
  if (is_array($snapshot)) {
    if (!empty($snapshot['screen_label'])) {
      $layout['screen_label'] = trim((string) $snapshot['screen_label']);
    }
    if (isset($snapshot['rows_count'])) {
      $layout['rows_count'] = (int) $snapshot['rows_count'];
    }
    if (isset($snapshot['seats_per_row'])) {
      $layout['seats_per_row'] = (int) $snapshot['seats_per_row'];
    }
    if (isset($snapshot['hidden_cells'])) {
      $layout['hidden_cells'] = app_api_parse_cell_set($snapshot['hidden_cells']);
    }
    if (isset($snapshot['disabled_cells'])) {
      $layout['disabled_cells'] = app_api_parse_cell_set($snapshot['disabled_cells']);
    }
    if (isset($snapshot['sofa_cells'])) {
      $layout['sofa_cells'] = app_api_parse_cell_set($snapshot['sofa_cells']);
    }
  }
  if (is_array($snapshot) && !empty($snapshot['blocks']) && is_array($snapshot['blocks'])) {
    $layout['blocks'] = app_api_normalize_hall_blocks($snapshot, $hall_row);
  }
  $reserved_keys = app_api_get_event_reserved_seat_keys((int) $event_row['ID_event'], (int) $ignore_reservation_user_id);
  $snapshot_seats = is_array($snapshot) && !empty($snapshot['seats']) && is_array($snapshot['seats'])
    ? $snapshot['seats']
    : [];
  $seat_rows = !empty($snapshot_seats) ? $snapshot_seats : app_api_get_hall_seat_rows($hall_id);

  $blocks_by_slug = [];
  foreach ($layout['blocks'] as $block) {
    $blocks_by_slug[$block['slug']] = $block;
  }

  $cells = [];
  foreach ($seat_rows as $seat_row) {
    $row_no = (int) ($seat_row['row_no'] ?? 0);
    $seat_no = (int) ($seat_row['seat_no'] ?? 0);
    if ($row_no <= 0 || $seat_no <= 0) {
      continue;
    }

    $raw_seat_key = $seat_row['seat_key'] ?? '';
    $block_slug = trim((string) ($seat_row['block_slug'] ?? ''));
    if ($block_slug === '') {
      $block_slug = app_api_extract_block_slug_from_seat_key($raw_seat_key);
    }
    $seat_key = app_api_normalize_seat_key($raw_seat_key, $row_no, $seat_no, $block_slug);
    $block_slug = app_api_extract_block_slug_from_seat_key($seat_key);
    $block = $blocks_by_slug[$block_slug] ?? $blocks_by_slug['main'] ?? null;
    $cell_key = $row_no . '-' . $seat_no;
    $is_disabled = isset($layout['disabled_cells'][$cell_key]) || ($block && isset($block['disabled_cells'][$cell_key]));
    $is_sofa = isset($layout['sofa_cells'][$cell_key]) || ($block && isset($block['sofa_cells'][$cell_key]));
    $is_reserved = isset($reserved_keys[$seat_key]);
    $is_active = ((int) ($seat_row['is_active'] ?? 1) === 1);
    $display_row_no = (int) ($seat_row['source_row_no'] ?? 0);
    if ($display_row_no <= 0) {
      $display_row_no = $row_no;
    }
    $display_seat_no = (int) ($seat_row['source_seat_no'] ?? 0);
    if ($display_seat_no <= 0) {
      $display_seat_no = $seat_no;
    }

    $status = 'available';
    if ($is_reserved) {
      $status = 'reserved';
    } elseif ($is_disabled || !$is_active) {
      $status = 'disabled';
    }

    $cells[] = [
      'id' => isset($seat_row['source_hall_seat_id']) ? (int) $seat_row['source_hall_seat_id'] : (isset($seat_row['id']) ? (int) $seat_row['id'] : null),
      'hall_id' => $hall_id,
      'block_slug' => $block_slug,
      'block_name' => (string) ($seat_row['block_name'] ?? ($block['title'] ?? 'Зал')),
      'block_type' => (string) ($seat_row['block_type'] ?? ($block['block_type'] ?? ($hall_row['hall_type'] ?? 'hall'))),
      'placement' => (string) ($seat_row['placement'] ?? ($block['placement'] ?? 'main_center')),
      'sort_order' => (int) ($seat_row['sort_order'] ?? 0),
      'row_no' => $row_no,
      'display_row_no' => $display_row_no,
      'row_label' => (string) ($seat_row['row_label'] ?? $row_no),
      'seat_no' => $seat_no,
      'display_seat_no' => $display_seat_no,
      'seat_label' => (string) ($seat_row['seat_label'] ?? $seat_no),
      'seat_key' => $seat_key,
      'seat_type' => $is_sofa ? 'sofa' : ($seat_row['seat_type'] ?? 'seat'),
      'seat_variant' => $seat_row['seat_variant'] ?? ($is_sofa ? 'sofa' : 'seat'),
      'seat_group' => $seat_row['seat_group'] ?? null,
      'status' => $status,
      'is_selectable' => $status === 'available',
    ];
  }

  $visual_cells = $cells;
  foreach ($layout['blocks'] as $block) {
    foreach ($block['hidden_cells'] as $cell_key => $_) {
      $parts = array_pad(explode('-', $cell_key, 2), 2, 0);
      [$row_no, $seat_no] = array_map('intval', $parts);
      if ($row_no <= 0 || $seat_no <= 0) {
        continue;
      }
      $visual_cells[] = [
        'id' => null,
        'hall_id' => $hall_id,
        'block_slug' => $block['slug'],
        'block_name' => $block['title'],
        'block_type' => $block['block_type'],
        'placement' => $block['placement'],
        'sort_order' => $block['sort_order'],
        'row_no' => $row_no,
        'display_row_no' => $row_no,
        'row_label' => (string) $row_no,
        'seat_no' => $seat_no,
        'display_seat_no' => $seat_no,
        'seat_label' => '',
        'seat_key' => $block['slug'] . '-hidden-r' . $row_no . '-s' . $seat_no,
        'seat_type' => 'hidden',
        'seat_variant' => 'hidden',
        'seat_group' => null,
        'status' => 'hidden',
        'is_selectable' => false,
      ];
    }
  }

  usort($visual_cells, function($a, $b) {
    return ((int) ($a['sort_order'] ?? 0) <=> (int) ($b['sort_order'] ?? 0))
      ?: strcmp((string) ($a['block_slug'] ?? ''), (string) ($b['block_slug'] ?? ''))
      ?: ((int) $a['row_no'] <=> (int) $b['row_no'])
      ?: ((int) $a['seat_no'] <=> (int) $b['seat_no']);
  });

  return [
    'id' => (int) $hall_row['id'],
    'name' => (string) $hall_row['name'],
    'hall_type' => (string) $hall_row['hall_type'],
    'screen_label' => $layout['screen_label'],
    'rows_count' => (int) $layout['rows_count'],
    'seats_per_row' => (int) $layout['seats_per_row'],
    'blocks' => array_map(function($block) {
      return [
        'title' => $block['title'],
        'slug' => $block['slug'],
        'block_type' => $block['block_type'],
        'placement' => $block['placement'],
        'rows_count' => $block['rows_count'],
        'seats_per_row' => $block['seats_per_row'],
        'sort_order' => $block['sort_order'],
      ];
    }, $layout['blocks']),
    'cells' => $visual_cells,
  ];
}

function app_api_build_booking_options($event_row) {
  $mode = app_api_event_booking_mode($event_row);
  if ($mode === 'application') {
    return [[
      'key' => 'individual',
      'label' => 'РЈС‡Р°СЃС‚РЅРёРє',
      'seat_count' => 1,
    ]];
  }

  if ($mode === 'seat') {
    $limit = 5;
    $options = [];
    for ($count = 1; $count <= $limit; $count++) {
      $options[] = [
        'key' => 'count_' . $count,
        'label' => app_api_event_family_option_label($count),
        'seat_count' => $count,
      ];
    }
    return $options;
  }

  return [[
    'key' => 'single',
    'label' => 'Запись',
    'seat_count' => 1,
  ]];
}

function app_api_build_booking_payload($event_row) {
  $user_id = get_current_user_id();
  $seat_map = app_api_build_event_seat_map($event_row, $user_id);
  $ticket_price = isset($event_row['TicketPrice']) ? (float) $event_row['TicketPrice'] : 0.0;
  $active_booking = null;
  if ($user_id) {
    $active_booking_id = app_api_get_active_booking_for_user((int) $event_row['ID_event'], $user_id);
    if ($active_booking_id) {
      $active_booking = app_api_build_booking_details($active_booking_id);
    }
  }

  return [
    'event' => [
      'id' => (int) $event_row['ID_event'],
      'title' => (string) $event_row['Name'],
      'category_slug' => (string) ($event_row['CategorySlug'] ?? ''),
      'date' => (string) $event_row['EventDate'],
      'place' => (string) ($event_row['Place'] ?? ''),
      'booking_type' => (string) ($event_row['BookingType'] ?? ''),
      'ticket_price' => $ticket_price,
      'hall_id' => isset($event_row['HallID']) ? (int) $event_row['HallID'] : null,
      'booking_mode' => app_api_event_booking_mode($event_row),
      'action_label' => app_api_event_action_label($event_row),
      'registration_status' => app_api_event_registration_status($event_row),
      'public_booking_starts_at' => app_api_event_public_booking_starts_at($event_row),
      'images' => app_api_event_images(
        (int) $event_row['ID_event'],
        $event_row['ExternalPhoto'] ?? null,
        $event_row['BannerPhoto'] ?? null
      ),
    ],
    'booking_options' => app_api_build_booking_options($event_row),
    'seat_map' => app_api_event_booking_mode($event_row) === 'seat' ? $seat_map : null,
    'active_booking' => $active_booking,
  ];
}

function app_api_get_active_booking_for_user($event_id, $user_id) {
  global $wpdb;
  $table = app_api_table('app_event_bookings');

  $booking_id = $wpdb->get_var($wpdb->prepare(
    "SELECT id
     FROM $table
     WHERE event_id=%d
       AND user_id=%d
       AND status IN ('pending', 'confirmed')
     ORDER BY created_at DESC
     LIMIT 1",
    (int) $event_id,
    (int) $user_id
  ));

  return $booking_id ? (int) $booking_id : null;
}

function app_api_event_booking_options(WP_REST_Request $r) {
  $event_row = app_api_get_event_row((int) $r['id']);
  if (!$event_row) return app_api_err('EVENT_NOT_FOUND', 404);
  if ((int) $event_row['Status'] !== 1) return app_api_err('EVENT_INACTIVE', 403);

  return app_api_ok(app_api_build_booking_payload($event_row));
}

function app_api_get_event_seat_inventory($event_row, $ignore_reservation_user_id = 0) {
  $seat_map = app_api_build_event_seat_map($event_row, (int) $ignore_reservation_user_id);
  $inventory = [];

  if (!$seat_map || empty($seat_map['cells'])) {
    return $inventory;
  }

  foreach ($seat_map['cells'] as $cell) {
    $inventory[$cell['seat_key']] = $cell;
  }

  return $inventory;
}

function app_api_normalize_booking_option($raw_option) {
  $option = strtolower(trim((string) $raw_option));
  if ($option === '') {
    return null;
  }
  if (preg_match('/^count_(\d+)$/', $option)) {
    return $option;
  }
  if ($option === 'individual' || $option === 'single') {
    return $option;
  }
  if (preg_match('/^\d+$/', $option)) {
    return 'count_' . ((int) $option);
  }
  return null;
}

function app_api_event_seat_is_booked($event_id, $seat_key) {
  global $wpdb;
  $booking_seats_table = app_api_table('app_event_booking_seats');
  $bookings_table = app_api_table('app_event_bookings');

  return (int) $wpdb->get_var($wpdb->prepare(
    "SELECT COUNT(*)
     FROM $booking_seats_table bs
     INNER JOIN $bookings_table b ON b.id = bs.booking_id
     WHERE bs.event_id=%d
       AND bs.seat_key=%s
       AND b.status IN ('pending', 'confirmed')",
    (int) $event_id,
    (string) $seat_key
  )) > 0;
}

function app_api_event_reserve_seat(WP_REST_Request $r) {
  global $wpdb;

  $event_row = app_api_get_event_row((int) $r['id']);
  if (!$event_row) return app_api_err('EVENT_NOT_FOUND', 404);
  if ((int) $event_row['Status'] !== 1) return app_api_err('EVENT_INACTIVE', 403);
  if (app_api_event_registration_status($event_row) === 'scheduled') {
    return app_api_err('BOOKING_NOT_OPEN_YET', 409, [
      'public_booking_starts_at' => app_api_event_public_booking_starts_at($event_row),
    ]);
  }

  $user_id = get_current_user_id();
  $seat_key = trim((string) $r->get_param('seat_key'));
  $action = strtolower(trim((string) $r->get_param('action')));
  if ($seat_key === '') return app_api_err('SEAT_KEY_REQUIRED', 422);
  if ($action !== 'release') $action = 'reserve';

  $reservations_table = app_api_table('app_event_seat_reservations');
  if ($wpdb->get_var("SHOW TABLES LIKE '{$reservations_table}'") !== $reservations_table) {
    return app_api_err('SEAT_RESERVATIONS_NOT_READY', 500);
  }
  $reservation_user_column = app_api_seat_reservation_user_column($reservations_table);
  if ($reservation_user_column === null) {
    return app_api_err('SEAT_RESERVATIONS_USER_COLUMN_MISSING', 500);
  }

  app_api_cleanup_expired_seat_reservations();

  if ($action === 'release') {
    $wpdb->update(
      $reservations_table,
      ['status' => 'released', 'updated_at' => current_time('mysql')],
      ['event_id' => (int) $event_row['ID_event'], 'seat_key' => $seat_key, $reservation_user_column => $user_id],
      ['%s', '%s'],
      ['%d', '%s', '%d']
    );
    return app_api_ok(app_api_build_booking_payload($event_row));
  }

  $inventory = app_api_get_event_seat_inventory($event_row, $user_id);
  $cell = $inventory[$seat_key] ?? null;
  if (!$cell) return app_api_err('SEAT_NOT_FOUND', 404, ['seat_key' => $seat_key]);
  if (($cell['status'] ?? '') !== 'available') {
    return app_api_err('SEAT_NOT_AVAILABLE', 409, app_api_build_booking_payload($event_row));
  }
  if (app_api_event_seat_is_booked((int) $event_row['ID_event'], $seat_key)) {
    return app_api_err('SEAT_ALREADY_BOOKED', 409, app_api_build_booking_payload($event_row));
  }

  $now = current_time('mysql');
  $expires_at = date('Y-m-d H:i:s', current_time('timestamp') + 10 * MINUTE_IN_SECONDS);
  $wpdb->query('START TRANSACTION');

  $existing = $wpdb->get_row($wpdb->prepare(
    "SELECT id, `$reservation_user_column` AS user_id, status, expires_at
     FROM $reservations_table
     WHERE event_id=%d AND seat_key=%s
     LIMIT 1 FOR UPDATE",
    (int) $event_row['ID_event'],
    $seat_key
  ), ARRAY_A);

  if ($existing) {
    $belongs_to_user = (int) $existing['user_id'] === (int) $user_id;
    $is_free = (string) $existing['status'] !== 'active' || strtotime((string) $existing['expires_at']) < current_time('timestamp');
    if (!$belongs_to_user && !$is_free) {
      $wpdb->query('ROLLBACK');
      return app_api_err('SEAT_NOT_AVAILABLE', 409, app_api_build_booking_payload($event_row));
    }

    $updated = $wpdb->update(
      $reservations_table,
      [
        $reservation_user_column => (int) $user_id,
        'status' => 'active',
        'expires_at' => $expires_at,
        'updated_at' => $now,
      ],
      ['id' => (int) $existing['id']],
      ['%d', '%s', '%s', '%s'],
      ['%d']
    );
    if ($updated === false) {
      $wpdb->query('ROLLBACK');
      return app_api_err('DB_UPDATE_FAILED', 500);
    }
  } else {
    $inserted = $wpdb->insert($reservations_table, [
      'event_id' => (int) $event_row['ID_event'],
      $reservation_user_column => (int) $user_id,
      'seat_key' => $seat_key,
      'status' => 'active',
      'expires_at' => $expires_at,
      'created_at' => $now,
      'updated_at' => $now,
    ], ['%d','%d','%s','%s','%s','%s','%s']);
    if (!$inserted) {
      $wpdb->query('ROLLBACK');
      return app_api_err('SEAT_NOT_AVAILABLE', 409, app_api_build_booking_payload($event_row));
    }
  }

  $wpdb->query('COMMIT');
  return app_api_ok(app_api_build_booking_payload($event_row));
}

function app_api_create_booking_tickets($event_id, $user_id, $booking_id, $selected_cells) {
  global $wpdb;
  $tickets_table = app_api_table('app_event_tickets');

  $tickets = [];
  if (empty($selected_cells)) {
    $ticket_code = app_api_generate_ticket_code();
    $qr_payload = 'TICKET:' . $ticket_code;
    $ticket_label = 'Запись подтверждена';

    $ok = $wpdb->insert($tickets_table, [
      'ID_event_FK' => (int) $event_id,
      'wp_user_id' => (int) $user_id,
      'ticket_code' => $ticket_code,
      'qr_payload' => $qr_payload,
      'PurchasedAt' => current_time('mysql'),
      'Status' => 1,
      'IsUsed' => 0,
      'UsedAt' => null,
      'ID_booking_FK' => (int) $booking_id,
      'TicketLabel' => $ticket_label,
    ], ['%d','%d','%s','%s','%s','%d','%d','%s','%d','%s']);

    if (!$ok) {
      return new WP_Error('DB_INSERT_FAILED', 'DB_INSERT_FAILED');
    }

    return [[
      'id' => (int) $wpdb->insert_id,
      'ticket_code' => $ticket_code,
      'qr_payload' => $qr_payload,
      'label' => $ticket_label,
      'row_label' => null,
      'seat_label' => null,
    ]];
  }

  foreach ($selected_cells as $index => $cell) {
    $ticket_code = app_api_generate_ticket_code();
    $qr_payload = 'TICKET:' . $ticket_code;
    $ticket_label = sprintf(
      'Ряд %s, место %s',
      $cell['row_label'],
      $cell['seat_label']
    );

    $ok = $wpdb->insert($tickets_table, [
      'ID_event_FK' => (int) $event_id,
      'wp_user_id' => (int) $user_id,
      'ticket_code' => $ticket_code,
      'qr_payload' => $qr_payload,
      'PurchasedAt' => current_time('mysql'),
      'Status' => 1,
      'IsUsed' => 0,
      'UsedAt' => null,
      'ID_booking_FK' => (int) $booking_id,
      'TicketLabel' => $ticket_label,
    ], ['%d','%d','%s','%s','%s','%d','%d','%s','%d','%s']);

    if (!$ok) {
      return new WP_Error('DB_INSERT_FAILED', 'DB_INSERT_FAILED');
    }

    $tickets[] = [
      'id' => (int) $wpdb->insert_id,
      'ticket_code' => $ticket_code,
      'qr_payload' => $qr_payload,
      'label' => $ticket_label,
      'row_label' => $cell['row_label'],
      'seat_label' => $cell['seat_label'],
    ];
  }

  return $tickets;
}

function app_api_build_booking_details($booking_id) {
  global $wpdb;

  $bookings_table = app_api_table('app_event_bookings');
  $events_table = app_api_table('app_events');
  $booking_seats_table = app_api_table('app_event_booking_seats');
  $tickets_table = app_api_table('app_event_tickets');

  $booking = $wpdb->get_row($wpdb->prepare(
    "SELECT * FROM $bookings_table WHERE id=%d LIMIT 1",
    (int) $booking_id
  ), ARRAY_A);

  if (!$booking) {
    return null;
  }

  $event_select = app_api_event_select_clause($events_table, [
    'ID_event', 'Name', 'CategorySlug', 'EventDate', 'Place', 'TicketPrice',
    'BookingType', 'HallID', 'ExternalPhoto', 'BannerPhoto',
    'PublicBookingStartsAt', 'Status'
  ]);
  $event = $wpdb->get_row($wpdb->prepare(
    "$event_select WHERE ID_event=%d LIMIT 1",
    (int) $booking['event_id']
  ), ARRAY_A);

  if (!$event) {
    return null;
  }

  $seats = $wpdb->get_results($wpdb->prepare(
    "SELECT hall_seat_id, seat_key, row_no, seat_no, seat_label, seat_variant, seat_group
     FROM $booking_seats_table
     WHERE booking_id=%d
     ORDER BY row_no ASC, seat_no ASC",
    (int) $booking_id
  ), ARRAY_A);

  $tickets = $wpdb->get_results($wpdb->prepare(
    "SELECT ID_ticket, ticket_code, qr_payload, Status, IsUsed, UsedAt, TicketLabel
     FROM $tickets_table
     WHERE ID_booking_FK=%d
     ORDER BY ID_ticket ASC",
    (int) $booking_id
  ), ARRAY_A);

  $option_definitions = [];
  foreach (app_api_build_booking_options($event) as $option_definition) {
    $option_definitions[$option_definition['key']] = $option_definition;
  }
  $option_key = (string) $booking['booking_type'];
  $option_definition = $option_definitions[$option_key] ?? [
    'key' => $option_key,
    'label' => $option_key,
    'seat_count' => count($seats),
  ];

  return [
    'booking' => [
      'id' => (int) $booking['id'],
      'code' => (string) $booking['booking_code'],
      'status' => (string) $booking['status'],
      'booking_type' => $option_definition['key'],
      'booking_type_label' => $option_definition['label'],
      'seat_summary' => (string) ($booking['seat_summary'] ?? ''),
      'total_amount' => isset($booking['total_amount']) ? (float) $booking['total_amount'] : 0.0,
      'created_at' => (string) $booking['created_at'],
    ],
    'event' => [
      'id' => (int) $event['ID_event'],
      'title' => (string) $event['Name'],
      'category_slug' => (string) ($event['CategorySlug'] ?? ''),
      'date' => (string) $event['EventDate'],
      'place' => (string) ($event['Place'] ?? ''),
      'ticket_price' => isset($event['TicketPrice']) ? (float) $event['TicketPrice'] : 0.0,
      'booking_type' => (string) ($event['BookingType'] ?? ''),
      'hall_id' => isset($event['HallID']) ? (int) $event['HallID'] : null,
      'booking_mode' => app_api_event_booking_mode($event),
      'action_label' => app_api_event_action_label($event),
      'registration_status' => app_api_event_registration_status($event),
      'public_booking_starts_at' => app_api_event_public_booking_starts_at($event),
      'images' => app_api_event_images(
        (int) $event['ID_event'],
        $event['ExternalPhoto'] ?? null,
        $event['BannerPhoto'] ?? null
      ),
    ],
    'seats' => array_map(function($seat) {
      return [
        'hall_seat_id' => isset($seat['hall_seat_id']) ? (int) $seat['hall_seat_id'] : null,
        'seat_key' => (string) ($seat['seat_key'] ?? ''),
        'row_no' => isset($seat['row_no']) ? (int) $seat['row_no'] : null,
        'seat_no' => isset($seat['seat_no']) ? (int) $seat['seat_no'] : null,
        'seat_label' => (string) ($seat['seat_label'] ?? ''),
        'seat_variant' => (string) ($seat['seat_variant'] ?? ''),
        'seat_group' => $seat['seat_group'] ?? null,
      ];
    }, $seats),
    'tickets' => array_map(function($ticket) {
      return [
        'id' => (int) $ticket['ID_ticket'],
        'ticket_code' => (string) $ticket['ticket_code'],
        'qr_payload' => (string) $ticket['qr_payload'],
        'label' => (string) ($ticket['TicketLabel'] ?? ''),
        'status' => (int) $ticket['Status'],
        'is_used' => (int) $ticket['IsUsed'] === 1,
        'used_at' => $ticket['UsedAt'] ? (string) $ticket['UsedAt'] : null,
      ];
    }, $tickets),
  ];
}

function app_api_event_create_booking(WP_REST_Request $r) {
  global $wpdb;

  $event_row = app_api_get_event_row((int) $r['id']);
  if (!$event_row) return app_api_err('EVENT_NOT_FOUND', 404);
  if ((int) $event_row['Status'] !== 1) return app_api_err('EVENT_INACTIVE', 403);
  $user_id = get_current_user_id();

  $existing_booking_id = app_api_get_active_booking_for_user((int) $event_row['ID_event'], $user_id);
  if ($existing_booking_id) {
    return app_api_err('ALREADY_BOOKED_THIS_EVENT', 409, [
      'booking_id' => $existing_booking_id,
    ]);
  }

  if (app_api_event_registration_status($event_row) === 'scheduled') {
    return app_api_err('BOOKING_NOT_OPEN_YET', 409, [
      'public_booking_starts_at' => app_api_event_public_booking_starts_at($event_row),
    ]);
  }

  $booking_type = app_api_normalize_booking_option($r->get_param('booking_type'));
  $option_definitions = [];
  foreach (app_api_build_booking_options($event_row) as $option_definition) {
    $option_definitions[$option_definition['key']] = $option_definition;
  }
  if (!$booking_type || !isset($option_definitions[$booking_type])) {
    return app_api_err('BOOKING_TYPE_INVALID', 422);
  }

  $selected_seat_keys = $r->get_param('seat_keys');
  if (!is_array($selected_seat_keys)) {
    $selected_seat_keys = [];
  }

  $selected_seat_keys = array_values(array_unique(array_filter(array_map(function($item) {
    return trim((string) $item);
  }, $selected_seat_keys), function($item) {
    return $item !== '';
  })));

  $required_seat_count = (int) $option_definitions[$booking_type]['seat_count'];
  $inventory = app_api_get_event_seat_inventory($event_row, $user_id);
  $needs_seats = app_api_event_booking_mode($event_row) === 'seat' && !empty($inventory);

  if ($needs_seats && count($selected_seat_keys) !== $required_seat_count) {
    return app_api_err('SEAT_COUNT_MISMATCH', 422, [
      'required_seat_count' => $required_seat_count,
    ]);
  }

  if (!$needs_seats) {
    $selected_seat_keys = [];
  }

  $selected_cells = [];
  foreach ($selected_seat_keys as $seat_key) {
    $cell = $inventory[$seat_key] ?? null;
    if (!$cell) {
      return app_api_err('SEAT_NOT_FOUND', 404, ['seat_key' => $seat_key]);
    }
    if (($cell['status'] ?? '') !== 'available') {
      return app_api_err('SEAT_NOT_AVAILABLE', 409, ['seat_key' => $seat_key]);
    }
    $selected_cells[] = $cell;
  }

  $bookings_table = app_api_table('app_event_bookings');
  $booking_seats_table = app_api_table('app_event_booking_seats');
  $applications_table = app_api_table('app_event_applications');
  $booking_code = app_api_generate_booking_code();
  $seat_summary = implode(', ', array_map(function($cell) {
    return sprintf('Ряд %s, место %s', $cell['row_label'], $cell['seat_label']);
  }, $selected_cells));
  $ticket_price = isset($event_row['TicketPrice']) ? (float) $event_row['TicketPrice'] : 0.0;
  $total_amount = $ticket_price * max(1, count($selected_cells));
  if (!$needs_seats && app_api_event_booking_mode($event_row) !== 'application') {
    $total_amount = $ticket_price;
  }
  if (app_api_event_booking_mode($event_row) === 'application') {
    $total_amount = 0.0;
  }

  $wpdb->query('START TRANSACTION');

  $booking_inserted = $wpdb->insert($bookings_table, [
    'event_id' => (int) $event_row['ID_event'],
    'user_id' => (int) $user_id,
    'booking_code' => $booking_code,
    'booking_type' => $booking_type,
    'status' => app_api_event_booking_mode($event_row) === 'application' ? 'pending' : 'confirmed',
    'seat_summary' => $seat_summary !== '' ? $seat_summary : null,
    'total_amount' => $total_amount,
  ], ['%d','%d','%s','%s','%s','%s','%f']);

  if (!$booking_inserted) {
    $wpdb->query('ROLLBACK');
    return app_api_err('DB_INSERT_FAILED', 500);
  }

  $booking_id = (int) $wpdb->insert_id;

  foreach ($selected_cells as $cell) {
    $seat_inserted = $wpdb->insert($booking_seats_table, [
      'booking_id' => $booking_id,
      'event_id' => (int) $event_row['ID_event'],
      'hall_seat_id' => isset($cell['id']) ? (int) $cell['id'] : 0,
      'seat_key' => (string) $cell['seat_key'],
      'row_no' => (int) $cell['row_no'],
      'seat_no' => (int) $cell['seat_no'],
      'seat_label' => (string) $cell['seat_label'],
      'seat_variant' => (string) ($cell['seat_variant'] ?? 'seat'),
      'seat_group' => $cell['seat_group'] ?? null,
    ], ['%d','%d','%d','%s','%d','%d','%s','%s','%s']);

    if (!$seat_inserted) {
      $wpdb->query('ROLLBACK');
      return app_api_err('SEAT_ALREADY_BOOKED', 409, ['seat_key' => $cell['seat_key']]);
    }
  }

  $reservations_table = app_api_table('app_event_seat_reservations');
  if ($wpdb->get_var("SHOW TABLES LIKE '{$reservations_table}'") === $reservations_table && !empty($selected_seat_keys)) {
    $reservation_user_column = app_api_seat_reservation_user_column($reservations_table);
    if ($reservation_user_column !== null) {
      $placeholders = implode(',', array_fill(0, count($selected_seat_keys), '%s'));
      $wpdb->query($wpdb->prepare(
        "UPDATE $reservations_table
         SET status='booked', updated_at=%s
         WHERE event_id=%d AND `$reservation_user_column`=%d AND seat_key IN ($placeholders)",
        array_merge([current_time('mysql'), (int) $event_row['ID_event'], (int) $user_id], $selected_seat_keys)
      ));
    }
  }

  if (app_api_event_booking_mode($event_row) === 'application') {
    $user = get_user_by('id', $user_id);
    $first_name = app_api_first_user_meta_value($user_id, ['first_name']);
    $last_name = app_api_first_user_meta_value($user_id, ['last_name']);
    $middle_name = app_api_first_user_meta_value($user_id, ['middle_name', 'patronymic', 'middleName']);
    $phone = app_api_first_user_meta_value($user_id, ['phone', 'billing_phone', 'mobile_phone']);

    $application_inserted = $wpdb->insert($applications_table, [
      'event_id' => (int) $event_row['ID_event'],
      'user_id' => (int) $user_id,
      'application_type' => 'individual',
      'participants_count' => 1,
      'captain_last_name' => $last_name !== '' ? $last_name : (string) ($user->display_name ?? 'Участник'),
      'captain_first_name' => $first_name !== '' ? $first_name : (string) ($user->user_login ?? 'Пользователь'),
      'captain_middle_name' => $middle_name !== '' ? $middle_name : null,
      'phone' => $phone !== '' ? $phone : 'Не указан',
      'status' => 'pending',
      'booking_id' => $booking_id,
    ], ['%d','%d','%s','%d','%s','%s','%s','%s','%s','%d']);

    if (!$application_inserted) {
      $wpdb->query('ROLLBACK');
      return app_api_err('DB_INSERT_FAILED', 500);
    }
  } else {
    $tickets = app_api_create_booking_tickets(
      (int) $event_row['ID_event'],
      (int) $user_id,
      $booking_id,
      $selected_cells
    );

    if (is_wp_error($tickets)) {
      $wpdb->query('ROLLBACK');
      return app_api_err('DB_INSERT_FAILED', 500);
    }
  }

  $wpdb->query('COMMIT');

  $details = app_api_build_booking_details($booking_id);
  if (!$details) {
    return app_api_err('BOOKING_NOT_FOUND', 404);
  }

  return app_api_ok($details, 201);
}

function app_api_bookings_list(WP_REST_Request $r) {
  global $wpdb;

  $user_id = get_current_user_id();
  $bookings_table = app_api_table('app_event_bookings');
  $events_table = app_api_table('app_events');
  [$page, $per, $offset] = app_api_pagination($r);
  $include_cancelled = ((int) $r->get_param('include_cancelled')) === 1;
  $where_status = $include_cancelled ? '' : " AND b.status<>'cancelled'";

  $booking_ids = $wpdb->get_col($wpdb->prepare(
    "SELECT b.id
     FROM $bookings_table b
     INNER JOIN $events_table e ON e.ID_event=b.event_id
     WHERE b.user_id=%d$where_status
     ORDER BY e.EventDate DESC, b.created_at DESC
     LIMIT %d OFFSET %d",
    $user_id,
    $per,
    $offset
  ));

  $total = (int) $wpdb->get_var($wpdb->prepare(
    "SELECT COUNT(*)
     FROM $bookings_table b
     WHERE b.user_id=%d$where_status",
    $user_id
  ));

  $items = [];
  foreach ($booking_ids as $booking_id) {
    $details = app_api_build_booking_details((int) $booking_id);
    if ($details) $items[] = $details;
  }

  return app_api_ok([
    'page' => $page,
    'per_page' => $per,
    'total' => $total,
    'items' => $items,
  ]);
}

function app_api_booking_get(WP_REST_Request $r) {
  global $wpdb;

  $booking_id = (int) $r['id'];
  $user_id = get_current_user_id();
  $is_admin = current_user_can('manage_options');
  $bookings_table = app_api_table('app_event_bookings');

  $booking = $wpdb->get_row($wpdb->prepare(
    "SELECT id, user_id FROM $bookings_table WHERE id=%d LIMIT 1",
    $booking_id
  ), ARRAY_A);

  if (!$booking) {
    return app_api_err('BOOKING_NOT_FOUND', 404);
  }

  if (!$is_admin && (int) $booking['user_id'] !== (int) $user_id) {
    return app_api_err('FORBIDDEN', 403);
  }

  $details = app_api_build_booking_details($booking_id);
  if (!$details) {
    return app_api_err('BOOKING_NOT_FOUND', 404);
  }

  return app_api_ok($details);
}

function app_api_booking_cancel(WP_REST_Request $r) {
  global $wpdb;

  $booking_id = (int) $r['id'];
  $user_id = get_current_user_id();
  $is_admin = current_user_can('manage_options');
  $bookings_table = app_api_table('app_event_bookings');
  $tickets_table = app_api_table('app_event_tickets');
  $applications_table = app_api_table('app_event_applications');

  $booking = $wpdb->get_row($wpdb->prepare(
    "SELECT id, user_id, status FROM $bookings_table WHERE id=%d LIMIT 1",
    $booking_id
  ), ARRAY_A);

  if (!$booking) {
    return app_api_err('BOOKING_NOT_FOUND', 404);
  }

  if (!$is_admin && (int) $booking['user_id'] !== (int) $user_id) {
    return app_api_err('FORBIDDEN', 403);
  }

  if ((string) $booking['status'] === 'cancelled') {
    return app_api_ok(['cancelled' => true, 'booking_id' => $booking_id]);
  }

  $wpdb->query('START TRANSACTION');

  $updated = $wpdb->update(
    $bookings_table,
    [
      'status' => 'cancelled',
      'cancelled_at' => current_time('mysql'),
    ],
    ['id' => $booking_id],
    ['%s', '%s'],
    ['%d']
  );

  if ($updated === false) {
    $wpdb->query('ROLLBACK');
    return app_api_err('DB_UPDATE_FAILED', 500);
  }

  $tickets_updated = $wpdb->update(
    $tickets_table,
    ['Status' => 0],
    ['ID_booking_FK' => $booking_id],
    ['%d'],
    ['%d']
  );

  if ($tickets_updated === false) {
    $wpdb->query('ROLLBACK');
    return app_api_err('DB_UPDATE_FAILED', 500);
  }

  if ($wpdb->get_var("SHOW TABLES LIKE '{$applications_table}'") === $applications_table) {
    $applications_updated = $wpdb->update(
      $applications_table,
      [
        'status' => 'cancelled',
        'updated_at' => current_time('mysql'),
      ],
      ['booking_id' => $booking_id],
      ['%s', '%s'],
      ['%d']
    );

    if ($applications_updated === false) {
      $wpdb->query('ROLLBACK');
      return app_api_err('DB_UPDATE_FAILED', 500);
    }
  }

  $wpdb->query('COMMIT');

  return app_api_ok([
    'cancelled' => true,
    'booking_id' => $booking_id,
  ]);
}
