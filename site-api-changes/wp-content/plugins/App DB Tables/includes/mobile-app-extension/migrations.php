<?php
function appdb_mobile_ext_run_incremental_migrations($from_version) {
    global $wpdb;
    $p = $wpdb->prefix;

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_events",
        'HallSnapshotJson',
        "ALTER TABLE {$p}app_events ADD COLUMN HallSnapshotJson LONGTEXT NULL AFTER HallID"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_halls",
        'sofa_cells',
        "ALTER TABLE {$p}app_event_halls ADD COLUMN sofa_cells TEXT NULL AFTER disabled_cells"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_hall_seats",
        'seat_key',
        "ALTER TABLE {$p}app_event_hall_seats ADD COLUMN seat_key VARCHAR(120) NULL AFTER seat_label"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_kb_article_blocks",
        'media_attachment_id',
        "ALTER TABLE {$p}app_kb_article_blocks ADD COLUMN media_attachment_id BIGINT UNSIGNED NULL AFTER embed_url"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_kb_article_blocks",
        'media_file_name',
        "ALTER TABLE {$p}app_kb_article_blocks ADD COLUMN media_file_name VARCHAR(255) NULL AFTER media_attachment_id"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_hall_seats",
        'seat_variant',
        "ALTER TABLE {$p}app_event_hall_seats ADD COLUMN seat_variant VARCHAR(32) NOT NULL DEFAULT 'seat' AFTER seat_type"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_hall_seats",
        'seat_group',
        "ALTER TABLE {$p}app_event_hall_seats ADD COLUMN seat_group VARCHAR(64) NULL AFTER seat_variant"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_key',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_key VARCHAR(120) NULL AFTER hall_seat_id"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'row_no',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN row_no INT UNSIGNED NULL AFTER seat_key"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_no',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_no INT UNSIGNED NULL AFTER row_no"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_label',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_label VARCHAR(50) NULL AFTER seat_no"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_variant',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_variant VARCHAR(32) NULL AFTER seat_label"
    );

    appdb_mobile_ext_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_group',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_group VARCHAR(64) NULL AFTER seat_variant"
    );

    $index_exists = $wpdb->get_var("SHOW INDEX FROM {$p}app_event_booking_seats WHERE Key_name = 'uq_event_seat_key'");
    if (!$index_exists) {
        $wpdb->query("
            ALTER TABLE {$p}app_event_booking_seats
            ADD UNIQUE KEY uq_event_seat_key (event_id, seat_key)
        ");
    }

    $seat_key_index_exists = $wpdb->get_var("SHOW INDEX FROM {$p}app_event_hall_seats WHERE Key_name = 'uq_hall_seat_key'");
    if (!$seat_key_index_exists) {
        $wpdb->query("
            ALTER TABLE {$p}app_event_hall_seats
            ADD UNIQUE KEY uq_hall_seat_key (hall_id, seat_key)
        ");
    }

    appdb_mobile_ext_backfill_hall_seat_data();
    appdb_mobile_ext_backfill_event_snapshots();
    appdb_mobile_ext_backfill_booking_seat_details();
}

