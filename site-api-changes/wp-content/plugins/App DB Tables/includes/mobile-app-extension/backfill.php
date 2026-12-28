<?php
function appdb_mobile_ext_backfill_hall_seat_data() {
    global $wpdb;
    $p = $wpdb->prefix;

    $table = "{$p}app_event_hall_seats";
    if (!appdb_mobile_ext_table_exists($table)) {
        return;
    }

    $rows = $wpdb->get_results("SELECT id, row_no, seat_no, seat_key, seat_variant, seat_group FROM {$table}", ARRAY_A);
    if (empty($rows)) {
        return;
    }

    foreach ($rows as $row) {
        $updates = [];
        $formats = [];

        if (empty($row['seat_key'])) {
            $updates['seat_key'] = 'r' . (int) $row['row_no'] . '-s' . (int) $row['seat_no'];
            $formats[] = '%s';
        }

        if (empty($row['seat_variant'])) {
            $updates['seat_variant'] = 'seat';
            $formats[] = '%s';
        }

        if (!empty($updates)) {
            $wpdb->update(
                $table,
                $updates,
                ['id' => (int) $row['id']],
                $formats,
                ['%d']
            );
        }
    }
}

function appdb_mobile_ext_build_hall_snapshot_from_db($hall_id) {
    global $wpdb;
    $p = $wpdb->prefix;

    $hall_table = "{$p}app_event_halls";
    $seat_table = "{$p}app_event_hall_seats";

    if (!appdb_mobile_ext_table_exists($hall_table) || !appdb_mobile_ext_table_exists($seat_table)) {
        return null;
    }

    $hall = $wpdb->get_row(
        $wpdb->prepare("SELECT * FROM {$hall_table} WHERE id = %d LIMIT 1", (int) $hall_id),
        ARRAY_A
    );

    if (!$hall) {
        return null;
    }

    $schema = json_decode((string) ($hall['schema_json'] ?? ''), true);
    if (!is_array($schema)) {
        $schema = [];
    }

    $blocks = [];
    if (!empty($schema['blocks']) && is_array($schema['blocks'])) {
        $blocks = $schema['blocks'];
    }
    if (empty($blocks)) {
        $blocks = [[
            'title'            => 'Зал',
            'slug'             => 'main',
            'block_type'       => !empty($hall['hall_type']) ? (string) $hall['hall_type'] : 'hall',
            'placement'        => 'main_center',
            'rows_count'       => (int) ($hall['rows_count'] ?? 0),
            'seats_per_row'    => (int) ($hall['seats_per_row'] ?? 0),
            'aisles_after'     => (string) ($hall['aisles_after'] ?? ''),
            'row_aisles_after' => [],
            'hidden_cells'     => (string) ($hall['hidden_cells'] ?? ''),
            'disabled_cells'   => (string) ($hall['disabled_cells'] ?? ''),
            'sofa_cells'       => (string) ($hall['sofa_cells'] ?? ''),
            'sort_order'       => 0,
        ]];
    }

    $blocks_by_slug = [];
    foreach ($blocks as $index => $block) {
        if (!is_array($block)) {
            continue;
        }
        $slug = trim((string) ($block['slug'] ?? ''));
        if ($slug === '') {
            $slug = 'main';
        }
        $normalized_block = [
            'title'            => trim((string) ($block['title'] ?? 'Зал')) ?: 'Зал',
            'slug'             => $slug,
            'block_type'       => trim((string) ($block['block_type'] ?? ($hall['hall_type'] ?? 'hall'))) ?: 'hall',
            'placement'        => trim((string) ($block['placement'] ?? 'main_center')) ?: 'main_center',
            'rows_count'       => (int) ($block['rows_count'] ?? 0),
            'seats_per_row'    => (int) ($block['seats_per_row'] ?? 0),
            'aisles_after'     => $block['aisles_after'] ?? '',
            'row_aisles_after' => $block['row_aisles_after'] ?? [],
            'hidden_cells'     => $block['hidden_cells'] ?? '',
            'disabled_cells'   => $block['disabled_cells'] ?? '',
            'sofa_cells'       => $block['sofa_cells'] ?? '',
            'sort_order'       => (int) ($block['sort_order'] ?? $index),
        ];
        $blocks_by_slug[$slug] = $normalized_block;
    }

    $seats = $wpdb->get_results(
        $wpdb->prepare(
            "SELECT * FROM {$seat_table} WHERE hall_id = %d ORDER BY sort_order ASC, row_no ASC, seat_no ASC",
            (int) $hall_id
        ),
        ARRAY_A
    );

    return [
        'hall_id'        => (int) $hall['id'],
        'hall_name'      => (string) $hall['name'],
        'screen_label'   => (string) ($hall['screen_label'] ?? 'Экран'),
        'rows_count'     => (int) ($hall['rows_count'] ?? 0),
        'seats_per_row'  => (int) ($hall['seats_per_row'] ?? 0),
        'max_visible_seats_in_row' => (int) ($hall['seats_per_row'] ?? 0),
        'aisles_after'   => (string) ($hall['aisles_after'] ?? ''),
        'hidden_cells'   => (string) ($hall['hidden_cells'] ?? ''),
        'disabled_cells' => (string) ($hall['disabled_cells'] ?? ''),
        'sofa_cells'     => (string) ($hall['sofa_cells'] ?? ''),
        'blocks'         => array_values($blocks_by_slug),
        'seats'          => array_map(static function ($seat) use ($blocks_by_slug, $hall) {
            $seat_key = !empty($seat['seat_key']) ? (string) $seat['seat_key'] : ('main-r' . (int) $seat['row_no'] . '-s' . (int) $seat['seat_no']);
            $block_slug = 'main';
            if (preg_match('/^(.+)-r\d+-s\d+$/', $seat_key, $matches)) {
                $block_slug = !empty($matches[1]) ? (string) $matches[1] : 'main';
            }
            $source_row_no = (int) $seat['row_no'];
            $source_seat_no = (int) $seat['seat_no'];
            if (preg_match('/^.+-r(\d+)-s(\d+)$/', $seat_key, $seat_matches)) {
                $source_row_no = (int) $seat_matches[1];
                $source_seat_no = (int) $seat_matches[2];
            }
            $block = $blocks_by_slug[$block_slug] ?? ($blocks_by_slug['main'] ?? null);
            return [
                'source_hall_seat_id' => (int) $seat['id'],
                'seat_key'            => $seat_key,
                'block_slug'          => $block_slug,
                'block_name'          => $block['title'] ?? 'Зал',
                'row_no'              => (int) $seat['row_no'],
                'row_label'           => (string) $seat['row_label'],
                'seat_no'             => (int) $seat['seat_no'],
                'seat_label'          => (string) $seat['seat_label'],
                'source_row_no'       => $source_row_no,
                'source_seat_no'      => $source_seat_no,
                'seat_type'           => (string) $seat['seat_type'],
                'seat_variant'        => !empty($seat['seat_variant']) ? (string) $seat['seat_variant'] : 'seat',
                'seat_group'          => !empty($seat['seat_group']) ? (string) $seat['seat_group'] : null,
                'is_active'           => (int) $seat['is_active'],
                'sort_order'          => (int) $seat['sort_order'],
                'block_type'          => $block['block_type'] ?? (!empty($hall['hall_type']) ? (string) $hall['hall_type'] : 'hall'),
                'placement'           => $block['placement'] ?? 'main_center',
            ];
        }, $seats),
    ];
}

function appdb_mobile_ext_backfill_event_snapshots() {
    global $wpdb;
    $p = $wpdb->prefix;

    $events_table = "{$p}app_events";
    if (!appdb_mobile_ext_table_exists($events_table)) {
        return;
    }

    if (!appdb_mobile_ext_table_has_column($events_table, 'HallSnapshotJson')) {
        return;
    }

    $events = $wpdb->get_results(
        "SELECT ID_event, HallID, HallSnapshotJson
         FROM {$events_table}
         WHERE HallID IS NOT NULL
           AND HallID > 0
           AND (HallSnapshotJson IS NULL OR HallSnapshotJson = '')",
        ARRAY_A
    );

    if (empty($events)) {
        return;
    }

    foreach ($events as $event) {
        $snapshot = appdb_mobile_ext_build_hall_snapshot_from_db((int) $event['HallID']);
        if (!$snapshot) {
            continue;
        }

        $wpdb->update(
            $events_table,
            ['HallSnapshotJson' => wp_json_encode($snapshot, JSON_UNESCAPED_UNICODE)],
            ['ID_event' => (int) $event['ID_event']],
            ['%s'],
            ['%d']
        );
    }
}

function appdb_mobile_ext_backfill_booking_seat_details() {
    global $wpdb;
    $p = $wpdb->prefix;

    $booking_seats_table = "{$p}app_event_booking_seats";
    $hall_seats_table = "{$p}app_event_hall_seats";

    if (!appdb_mobile_ext_table_exists($booking_seats_table) || !appdb_mobile_ext_table_exists($hall_seats_table)) {
        return;
    }

    if (!appdb_mobile_ext_table_has_column($booking_seats_table, 'seat_key')) {
        return;
    }

    $rows = $wpdb->get_results(
        "SELECT bs.id, bs.hall_seat_id, hs.row_no, hs.seat_no, hs.seat_label, hs.seat_key, hs.seat_variant, hs.seat_group
         FROM {$booking_seats_table} bs
         INNER JOIN {$hall_seats_table} hs ON hs.id = bs.hall_seat_id
         WHERE bs.hall_seat_id IS NOT NULL
           AND (bs.seat_key IS NULL OR bs.seat_key = '')",
        ARRAY_A
    );

    if (empty($rows)) {
        return;
    }

    foreach ($rows as $row) {
        $wpdb->update(
            $booking_seats_table,
            [
                'seat_key'     => !empty($row['seat_key']) ? $row['seat_key'] : ('r' . (int) $row['row_no'] . '-s' . (int) $row['seat_no']),
                'row_no'       => (int) $row['row_no'],
                'seat_no'      => (int) $row['seat_no'],
                'seat_label'   => (string) $row['seat_label'],
                'seat_variant' => !empty($row['seat_variant']) ? (string) $row['seat_variant'] : 'seat',
                'seat_group'   => !empty($row['seat_group']) ? (string) $row['seat_group'] : null,
            ],
            ['id' => (int) $row['id']],
            ['%s', '%d', '%d', '%s', '%s', '%s'],
            ['%d']
        );
    }
}

