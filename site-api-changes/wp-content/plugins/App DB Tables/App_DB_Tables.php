<?php
/**
 * Plugin Name: App DB Tables
 * Description: Creates custom tables for News, KB, Events, Tickets, Halls, Bookings and Favorites.
 * Version: 1.6.5
 */

if (!defined('ABSPATH')) {
    exit;
}

define('APPDB_SCHEMA_VERSION', '1.6.5');

register_activation_hook(__FILE__, 'appdb_activate_plugin');
add_action('plugins_loaded', 'appdb_maybe_upgrade');

$appdb_mobile_extension = plugin_dir_path(__FILE__) . 'includes/mobile-app-extension/loader.php';
if (file_exists($appdb_mobile_extension)) {
    require_once $appdb_mobile_extension;
}

function appdb_activate_plugin() {
    appdb_create_tables();
    appdb_run_incremental_migrations('0.0.0');
    update_option('appdb_schema_version', APPDB_SCHEMA_VERSION);
}

function appdb_maybe_upgrade() {
    $installed = get_option('appdb_schema_version', '1.1.1');

    if (version_compare($installed, APPDB_SCHEMA_VERSION, '<')) {
        appdb_create_tables();
        appdb_run_incremental_migrations($installed);
        update_option('appdb_schema_version', APPDB_SCHEMA_VERSION);
    }
}

function appdb_table_exists($table_name) {
    global $wpdb;

    $found = $wpdb->get_var(
        $wpdb->prepare("SHOW TABLES LIKE %s", $table_name)
    );

    return $found === $table_name;
}

function appdb_table_has_column($table_name, $column_name) {
    global $wpdb;

    if (!appdb_table_exists($table_name)) {
        return false;
    }

    $found = $wpdb->get_var(
        $wpdb->prepare("SHOW COLUMNS FROM {$table_name} LIKE %s", $column_name)
    );

    return !empty($found);
}

function appdb_add_column_if_missing($table_name, $column_name, $alter_sql) {
    global $wpdb;

    if (!appdb_table_exists($table_name)) {
        return;
    }

    if (appdb_table_has_column($table_name, $column_name)) {
        return;
    }

    $wpdb->query($alter_sql);
}

function appdb_index_exists($table_name, $index_name) {
    global $wpdb;

    if (!appdb_table_exists($table_name)) {
        return false;
    }

    $found = $wpdb->get_var(
        $wpdb->prepare("SHOW INDEX FROM {$table_name} WHERE Key_name = %s", $index_name)
    );

    return !empty($found);
}

function appdb_add_index_if_missing($table_name, $index_name, $alter_sql) {
    global $wpdb;

    if (!appdb_table_exists($table_name)) {
        return;
    }

    if (appdb_index_exists($table_name, $index_name)) {
        return;
    }

    $wpdb->query($alter_sql);
}

function appdb_get_database_name() {
    global $wpdb;

    if (!empty($wpdb->dbname)) {
        return (string) $wpdb->dbname;
    }

    if (defined('DB_NAME') && !empty(DB_NAME)) {
        return (string) DB_NAME;
    }

    return (string) $wpdb->get_var('SELECT DATABASE()');
}

function appdb_fk_name_exists($constraint_name, $table_name = '') {
    global $wpdb;

    $database_name = appdb_get_database_name();
    $result = null;

    if ($database_name !== '') {
        $sql = "
            SELECT CONSTRAINT_NAME
            FROM information_schema.TABLE_CONSTRAINTS
            WHERE CONSTRAINT_SCHEMA = %s
              AND CONSTRAINT_NAME = %s
              AND CONSTRAINT_TYPE = 'FOREIGN KEY'
        ";

        $params = [$database_name, $constraint_name];

        if ($table_name !== '') {
            $sql .= " AND TABLE_NAME = %s";
            $params[] = $table_name;
        }

        $sql .= " LIMIT 1";

        $result = $wpdb->get_var(
            $wpdb->prepare($sql, $params)
        );
    }

    if (!empty($result)) {
        return true;
    }

    if ($table_name !== '' && appdb_table_exists($table_name)) {
        $create_table_row = $wpdb->get_row("SHOW CREATE TABLE {$table_name}", ARRAY_N);

        if (!empty($create_table_row[1]) && strpos($create_table_row[1], "CONSTRAINT `{$constraint_name}`") !== false) {
            return true;
        }
    }

    return false;
}

function appdb_add_fk_if_missing($table_name, $constraint_name, $alter_sql) {
    global $wpdb;

    if (!appdb_table_exists($table_name)) {
        return;
    }

    if (appdb_fk_name_exists($constraint_name, $table_name)) {
        return;
    }

    $wpdb->query($alter_sql);
}

function appdb_create_tables() {
    global $wpdb;

    require_once ABSPATH . 'wp-admin/includes/upgrade.php';

    $charset_collate = $wpdb->get_charset_collate();
    $p = $wpdb->prefix;
    $sql = [];

    // News
    $sql[] = "CREATE TABLE {$p}app_news (
        ID_News BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        Title VARCHAR(255) NOT NULL,
        Text LONGTEXT NOT NULL,
        ExternalPhoto VARCHAR(500) NULL,
        CreatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        Status TINYINT(1) NOT NULL DEFAULT 1,
        Audience VARCHAR(20) NOT NULL DEFAULT 'all',
        PRIMARY KEY (ID_News),
        KEY idx_status_audience_created (Status, Audience, CreatedAt)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_news_photos (
        Id_photo BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        Photo VARCHAR(500) NOT NULL,
        ID_News_FK BIGINT UNSIGNED NOT NULL,
        PRIMARY KEY (Id_photo),
        KEY idx_news_fk (ID_News_FK)
    ) $charset_collate;";

    // Knowledge Base
    $sql[] = "CREATE TABLE {$p}app_kb_topics (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        parent_id BIGINT UNSIGNED NULL,
        title VARCHAR(255) NOT NULL,
        slug VARCHAR(200) NOT NULL,
        description TEXT NULL,
        sort_order INT NOT NULL DEFAULT 0,
        status TINYINT(1) NOT NULL DEFAULT 1,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uq_kb_topic_slug (slug),
        KEY idx_parent_status_sort (parent_id, status, sort_order),
        KEY idx_status_sort (status, sort_order)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_kb_articles (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        topic_id BIGINT UNSIGNED NOT NULL,
        title VARCHAR(255) NOT NULL,
        slug VARCHAR(200) NOT NULL,
        lead_text TEXT NULL,
        sort_order INT NOT NULL DEFAULT 0,
        status TINYINT(1) NOT NULL DEFAULT 1,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uq_kb_article_slug (slug),
        KEY idx_topic_status_sort (topic_id, status, sort_order),
        KEY idx_status_sort (status, sort_order)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_kb_article_blocks (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        article_id BIGINT UNSIGNED NOT NULL,
        block_type VARCHAR(30) NOT NULL,
        title VARCHAR(255) NULL,
        content LONGTEXT NULL,
        media_url VARCHAR(500) NULL,
        embed_url VARCHAR(500) NULL,
        media_attachment_id BIGINT UNSIGNED NULL,
        media_file_name VARCHAR(255) NULL,
        settings_json LONGTEXT NULL,
        sort_order INT NOT NULL DEFAULT 0,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (id),
        KEY idx_article_sort (article_id, sort_order),
        KEY idx_block_type (block_type)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_kb_block_files (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        block_id BIGINT UNSIGNED NOT NULL,
        file_url VARCHAR(500) NOT NULL,
        file_title VARCHAR(255) NULL,
        file_name VARCHAR(255) NULL,
        sort_order INT NOT NULL DEFAULT 0,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (id),
        KEY idx_block_sort (block_id, sort_order)
    ) $charset_collate;";

    // Activity
    $sql[] = "CREATE TABLE {$p}app_activity_items (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        title VARCHAR(255) NOT NULL,
        slug VARCHAR(200) NOT NULL,
        description TEXT NULL,
        sort_order INT NOT NULL DEFAULT 0,
        status TINYINT(1) NOT NULL DEFAULT 1,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uq_activity_item_slug (slug),
        KEY idx_activity_status_sort (status, sort_order)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_activity_blocks (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        item_id BIGINT UNSIGNED NOT NULL,
        block_type VARCHAR(30) NOT NULL,
        title VARCHAR(255) NULL,
        content LONGTEXT NULL,
        media_url VARCHAR(500) NULL,
        media_attachment_id BIGINT UNSIGNED NULL,
        media_file_name VARCHAR(255) NULL,
        sort_order INT NOT NULL DEFAULT 0,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (id),
        KEY idx_activity_item_sort (item_id, sort_order),
        KEY idx_activity_block_type (block_type)
    ) $charset_collate;";

    // Events
    $sql[] = "CREATE TABLE {$p}app_events (
        ID_event BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        Name VARCHAR(255) NOT NULL,
        Slug VARCHAR(200) NULL,
        CategorySlug VARCHAR(100) NOT NULL DEFAULT 'other',
        EventDate DATETIME NOT NULL,
        EndDate DATETIME NULL,
        Place VARCHAR(255) NOT NULL DEFAULT '',
        City VARCHAR(255) NULL,
        VenueName VARCHAR(255) NULL,
        VenueAddress VARCHAR(255) NULL,
        MeetingPoint VARCHAR(255) NULL,
        Capacity INT UNSIGNED NOT NULL DEFAULT 0,
        TicketPrice DECIMAL(10,2) NOT NULL DEFAULT 0.00,
        ShortDescription TEXT NULL,
        FullDescription LONGTEXT NULL,
        ExternalPhoto VARCHAR(500) NULL,
        BannerPhoto VARCHAR(500) NULL,
        BookingType VARCHAR(20) NOT NULL DEFAULT 'request',
        HallID BIGINT UNSIGNED NULL,
        HallSnapshotJson LONGTEXT NULL,
        PublicBookingStartsAt DATETIME NULL,
        TicketLimitRulesJson LONGTEXT NULL,
        Featured TINYINT(1) NOT NULL DEFAULT 0,
        SortOrder INT NOT NULL DEFAULT 0,
        MaxTicketsPerUser INT UNSIGNED NOT NULL DEFAULT 1,
        MovieGenre VARCHAR(255) NULL,
        MovieProduction VARCHAR(255) NULL,
        MovieDuration VARCHAR(255) NULL,
        Status TINYINT(1) NOT NULL DEFAULT 1,
        CreatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (ID_event),
        KEY idx_status_date (Status, EventDate),
        KEY idx_category_date (CategorySlug, EventDate),
        KEY idx_hall_id (HallID)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_categories (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        name VARCHAR(190) NOT NULL,
        slug VARCHAR(190) NOT NULL,
        icon_class VARCHAR(100) NULL,
        sort_order INT NOT NULL DEFAULT 0,
        status TINYINT(1) NOT NULL DEFAULT 1,
        PRIMARY KEY (id),
        UNIQUE KEY uq_slug (slug)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_galleries (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        event_id BIGINT UNSIGNED NOT NULL,
        image_url VARCHAR(500) NOT NULL,
        sort_order INT NOT NULL DEFAULT 0,
        PRIMARY KEY (id),
        KEY idx_event_gallery (event_id, sort_order)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_halls (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        name VARCHAR(255) NOT NULL,
        slug VARCHAR(200) NOT NULL,
        hall_type VARCHAR(80) NULL,
        screen_label VARCHAR(120) NULL,
        rows_count INT UNSIGNED NOT NULL DEFAULT 0,
        seats_per_row INT UNSIGNED NOT NULL DEFAULT 0,
        aisles_after VARCHAR(255) NULL,
        hidden_cells TEXT NULL,
        disabled_cells TEXT NULL,
        sofa_cells TEXT NULL,
        schema_json LONGTEXT NULL,
        status TINYINT(1) NOT NULL DEFAULT 1,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (id),
        UNIQUE KEY uq_hall_slug (slug)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_hall_seats (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        hall_id BIGINT UNSIGNED NOT NULL,
        row_no INT UNSIGNED NOT NULL,
        row_label VARCHAR(50) NOT NULL,
        seat_no INT UNSIGNED NOT NULL,
        seat_label VARCHAR(50) NOT NULL,
        seat_key VARCHAR(120) NULL,
        seat_type VARCHAR(20) NOT NULL DEFAULT 'seat',
        seat_variant VARCHAR(32) NOT NULL DEFAULT 'seat',
        seat_group VARCHAR(64) NULL,
        is_active TINYINT(1) NOT NULL DEFAULT 1,
        sort_order INT NOT NULL DEFAULT 0,
        PRIMARY KEY (id),
        UNIQUE KEY uq_hall_seat (hall_id, row_no, seat_no),
        UNIQUE KEY uq_hall_seat_key (hall_id, seat_key)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_bookings (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        event_id BIGINT UNSIGNED NOT NULL,
        user_id BIGINT UNSIGNED NOT NULL,
        created_by_admin_user_id BIGINT UNSIGNED NULL,
        booking_code VARCHAR(64) NOT NULL,
        booking_type VARCHAR(20) NOT NULL DEFAULT 'request',
        status VARCHAR(20) NOT NULL DEFAULT 'confirmed',
        customer_last_name VARCHAR(120) NULL,
        customer_first_name VARCHAR(120) NULL,
        customer_middle_name VARCHAR(120) NULL,
        customer_phone VARCHAR(50) NULL,
        seat_summary VARCHAR(255) NULL,
        total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        cancelled_at DATETIME NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uq_booking_code (booking_code),
        KEY idx_event_user_status (event_id, user_id, status)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_booking_seats (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        booking_id BIGINT UNSIGNED NOT NULL,
        event_id BIGINT UNSIGNED NOT NULL,
        hall_seat_id BIGINT UNSIGNED NULL,
        seat_key VARCHAR(120) NULL,
        row_no INT UNSIGNED NULL,
        seat_no INT UNSIGNED NULL,
        seat_label VARCHAR(50) NULL,
        seat_variant VARCHAR(32) NULL,
        seat_group VARCHAR(64) NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uq_event_seat (event_id, hall_seat_id),
        UNIQUE KEY uq_event_seat_key (event_id, seat_key),
        KEY idx_booking_id (booking_id),
        KEY idx_hall_seat_id (hall_seat_id),
        KEY idx_seat_key (seat_key)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_seat_reservations (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        event_id BIGINT UNSIGNED NOT NULL,
        hall_seat_id BIGINT UNSIGNED NULL,
        seat_key VARCHAR(120) NOT NULL,
        reserved_for_user_id BIGINT UNSIGNED NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'active',
        starts_at DATETIME NULL,
        expires_at DATETIME NULL,
        note VARCHAR(255) NULL,
        created_by BIGINT UNSIGNED NULL,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uq_event_reservation_active (event_id, seat_key, status),
        KEY idx_event_reservation_status (event_id, status),
        KEY idx_event_reservation_user (reserved_for_user_id),
        KEY idx_event_reservation_hall_seat (hall_seat_id)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_seat_holds (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        event_id BIGINT UNSIGNED NOT NULL,
        hall_seat_id BIGINT UNSIGNED NULL,
        seat_key VARCHAR(120) NOT NULL,
        user_id BIGINT UNSIGNED NULL,
        hold_token VARCHAR(64) NOT NULL,
        expires_at DATETIME NOT NULL,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uq_event_seat_hold (event_id, seat_key),
        KEY idx_event_expires (event_id, expires_at),
        KEY idx_hold_token (hold_token),
        KEY idx_user_event (user_id, event_id)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_applications (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        event_id BIGINT UNSIGNED NOT NULL,
        booking_id BIGINT UNSIGNED NULL,
        user_id BIGINT UNSIGNED NOT NULL DEFAULT 0,
        application_type VARCHAR(20) NOT NULL DEFAULT 'individual',
        participants_count SMALLINT UNSIGNED NOT NULL DEFAULT 1,
        team_name VARCHAR(190) NULL,
        captain_last_name VARCHAR(120) NOT NULL,
        captain_first_name VARCHAR(120) NOT NULL,
        captain_middle_name VARCHAR(120) NULL,
        phone VARCHAR(50) NOT NULL,
        members_json LONGTEXT NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'pending',
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME NULL,
        PRIMARY KEY (id),
        KEY idx_event_application_status (event_id, status),
        KEY idx_event_application_user (user_id, event_id),
        KEY idx_application_booking (booking_id)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_favorites (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        event_id BIGINT UNSIGNED NOT NULL,
        user_id BIGINT UNSIGNED NOT NULL,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (id),
        UNIQUE KEY uq_event_user (event_id, user_id)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_event_tickets (
        ID_ticket BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        ID_event_FK BIGINT UNSIGNED NOT NULL,
        ID_booking_FK BIGINT UNSIGNED NULL,
        wp_user_id BIGINT UNSIGNED NOT NULL,
        ticket_code VARCHAR(64) NOT NULL,
        qr_payload VARCHAR(255) NOT NULL,
        TicketLabel VARCHAR(255) NULL,
        PurchasedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        Status TINYINT(1) NOT NULL DEFAULT 1,
        IsUsed TINYINT(1) NOT NULL DEFAULT 0,
        UsedAt DATETIME NULL,
        PRIMARY KEY (ID_ticket),
        UNIQUE KEY uq_ticket_code (ticket_code),
        KEY idx_event_user (ID_event_FK, wp_user_id),
        KEY idx_booking_fk (ID_booking_FK)
    ) $charset_collate;";

    // Preferences
    $sql[] = "CREATE TABLE {$p}app_pref_categories (
        ID_category BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        Name VARCHAR(255) NOT NULL,
        Slug VARCHAR(200) NOT NULL,
        SortOrder INT NOT NULL DEFAULT 0,
        Status TINYINT(1) NOT NULL DEFAULT 1,
        CreatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (ID_category),
        UNIQUE KEY uq_pref_category_slug (Slug),
        KEY idx_pref_category_status_sort (Status, SortOrder, Name)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_preferences (
        ID_preference BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        Title VARCHAR(255) NOT NULL,
        Description LONGTEXT NULL,
        ExternalPhoto VARCHAR(500) NULL,
        LinkUrl VARCHAR(500) NULL,
        ID_category_FK BIGINT UNSIGNED NULL,
        SortOrder INT NOT NULL DEFAULT 0,
        Status TINYINT(1) NOT NULL DEFAULT 1,
        CreatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (ID_preference),
        KEY idx_pref_status_category_sort (Status, ID_category_FK, SortOrder, CreatedAt),
        KEY idx_pref_category_fk (ID_category_FK)
    ) $charset_collate;";

    // Appeals
    $sql[] = "CREATE TABLE {$p}app_appeals (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        legacy_post_id BIGINT UNSIGNED NULL,
        user_id BIGINT UNSIGNED NULL,
        reporter_hash CHAR(64) NULL,
        subject VARCHAR(255) NOT NULL,
        appeal_type VARCHAR(30) NOT NULL DEFAULT 'question',
        message LONGTEXT NOT NULL,
        is_anonymous TINYINT(1) NOT NULL DEFAULT 0,
        response LONGTEXT NULL,
        response_date DATE NULL,
        expected_response_date DATE NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'new',
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uq_legacy_post_id (legacy_post_id),
        KEY idx_user_created (user_id, created_at),
        KEY idx_reporter_hash_created (reporter_hash, created_at),
        KEY idx_status_created (status, created_at),
        KEY idx_type_created (appeal_type, created_at)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_notifications (
        id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        user_id BIGINT UNSIGNED NULL,
        reporter_hash CHAR(64) NULL,
        notification_type VARCHAR(50) NOT NULL,
        title VARCHAR(255) NOT NULL,
        message LONGTEXT NOT NULL,
        action_url VARCHAR(500) NULL,
        related_type VARCHAR(50) NULL,
        related_id BIGINT UNSIGNED NULL,
        dedupe_key VARCHAR(191) NULL,
        is_read TINYINT(1) NOT NULL DEFAULT 0,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        read_at DATETIME NULL,
        PRIMARY KEY (id),
        UNIQUE KEY uq_dedupe_key (dedupe_key),
        KEY idx_user_created (user_id, created_at),
        KEY idx_reporter_hash_created (reporter_hash, created_at),
        KEY idx_user_unread (user_id, is_read, created_at),
        KEY idx_notification_related (notification_type, related_type, related_id)
    ) $charset_collate;";

    foreach ($sql as $query) {
        dbDelta($query);
    }

    appdb_add_foreign_keys();
    appdb_seed_event_categories();
}

function appdb_run_incremental_migrations($from_version) {
    global $wpdb;
    $p = $wpdb->prefix;

    appdb_add_column_if_missing(
        "{$p}app_events",
        'HallSnapshotJson',
        "ALTER TABLE {$p}app_events ADD COLUMN HallSnapshotJson LONGTEXT NULL AFTER HallID"
    );

    appdb_add_column_if_missing(
        "{$p}app_events",
        'PublicBookingStartsAt',
        "ALTER TABLE {$p}app_events ADD COLUMN PublicBookingStartsAt DATETIME NULL AFTER HallSnapshotJson"
    );

    appdb_add_column_if_missing(
        "{$p}app_events",
        'TicketLimitRulesJson',
        "ALTER TABLE {$p}app_events ADD COLUMN TicketLimitRulesJson LONGTEXT NULL AFTER PublicBookingStartsAt"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_halls",
        'sofa_cells',
        "ALTER TABLE {$p}app_event_halls ADD COLUMN sofa_cells TEXT NULL AFTER disabled_cells"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_hall_seats",
        'seat_key',
        "ALTER TABLE {$p}app_event_hall_seats ADD COLUMN seat_key VARCHAR(120) NULL AFTER seat_label"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_hall_seats",
        'seat_variant',
        "ALTER TABLE {$p}app_event_hall_seats ADD COLUMN seat_variant VARCHAR(32) NOT NULL DEFAULT 'seat' AFTER seat_type"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_hall_seats",
        'seat_group',
        "ALTER TABLE {$p}app_event_hall_seats ADD COLUMN seat_group VARCHAR(64) NULL AFTER seat_variant"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_key',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_key VARCHAR(120) NULL AFTER hall_seat_id"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'row_no',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN row_no INT UNSIGNED NULL AFTER seat_key"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_no',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_no INT UNSIGNED NULL AFTER row_no"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_label',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_label VARCHAR(50) NULL AFTER seat_no"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_variant',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_variant VARCHAR(32) NULL AFTER seat_label"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_booking_seats",
        'seat_group',
        "ALTER TABLE {$p}app_event_booking_seats ADD COLUMN seat_group VARCHAR(64) NULL AFTER seat_variant"
    );

    appdb_add_column_if_missing(
        "{$p}app_event_bookings",
        'created_by_admin_user_id',
        "ALTER TABLE {$p}app_event_bookings ADD COLUMN created_by_admin_user_id BIGINT UNSIGNED NULL AFTER user_id"
    );

    appdb_add_index_if_missing(
        "{$p}app_event_booking_seats",
        'uq_event_seat_key',
        "ALTER TABLE {$p}app_event_booking_seats ADD UNIQUE KEY uq_event_seat_key (event_id, seat_key)"
    );

    appdb_add_index_if_missing(
        "{$p}app_event_hall_seats",
        'uq_hall_seat_key',
        "ALTER TABLE {$p}app_event_hall_seats ADD UNIQUE KEY uq_hall_seat_key (hall_id, seat_key)"
    );

    appdb_backfill_hall_seat_data();
    appdb_backfill_booking_seat_details();
    appdb_normalize_legacy_seat_keys();
    appdb_backfill_event_snapshots();
    appdb_refresh_event_snapshots_with_blocks();

    appdb_add_column_if_missing(
        "{$p}app_event_applications",
        'booking_id',
        "ALTER TABLE {$p}app_event_applications ADD COLUMN booking_id BIGINT UNSIGNED NULL AFTER event_id"
    );

    appdb_add_index_if_missing(
        "{$p}app_event_applications",
        'idx_application_booking',
        "ALTER TABLE {$p}app_event_applications ADD KEY idx_application_booking (booking_id)"
    );

    appdb_recreate_fk_with_delete_rule(
        "{$p}app_event_tickets",
        'fk_event_ticket_booking',
        'CASCADE',
        "ALTER TABLE {$p}app_event_tickets
            ADD CONSTRAINT fk_event_ticket_booking
            FOREIGN KEY (ID_booking_FK) REFERENCES {$p}app_event_bookings(id)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_applications",
        'fk_event_application_booking',
        "ALTER TABLE {$p}app_event_applications
            ADD CONSTRAINT fk_event_application_booking
            FOREIGN KEY (booking_id) REFERENCES {$p}app_event_bookings(id)
            ON DELETE CASCADE"
    );

    appdb_backfill_application_booking_links();

    if (version_compare($from_version, '1.6.0', '<')) {
        $kb_tables = [
            "{$p}app_kb_topics",
            "{$p}app_kb_articles",
            "{$p}app_kb_article_blocks",
            "{$p}app_kb_block_files",
        ];

        foreach ($kb_tables as $kb_table) {
            if (!appdb_table_exists($kb_table)) {
                appdb_create_tables();
                break;
            }
        }

        $can_drop_legacy_kb = true;

        foreach ($kb_tables as $kb_table) {
            if (!appdb_table_exists($kb_table)) {
                $can_drop_legacy_kb = false;
                break;
            }
        }

        if ($can_drop_legacy_kb) {
            $wpdb->query("DROP TABLE IF EXISTS {$p}app_kb_photos");
            $wpdb->query("DROP TABLE IF EXISTS {$p}app_kb");
        }
    }

    if (version_compare($from_version, '1.6.1', '<')) {
        appdb_add_column_if_missing(
            "{$p}app_kb_article_blocks",
            'media_attachment_id',
            "ALTER TABLE {$p}app_kb_article_blocks ADD COLUMN media_attachment_id BIGINT UNSIGNED NULL AFTER embed_url"
        );

        appdb_add_column_if_missing(
            "{$p}app_kb_article_blocks",
            'media_file_name',
            "ALTER TABLE {$p}app_kb_article_blocks ADD COLUMN media_file_name VARCHAR(255) NULL AFTER media_attachment_id"
        );
    }

    if (version_compare($from_version, '1.6.4', '<')) {
        appdb_migrate_employee_appeals_to_custom_table();
    }
}

function appdb_appeal_reporter_hash($user_id) {
    $user_id = (int) $user_id;

    if ($user_id <= 0) {
        return null;
    }

    return hash_hmac(
        'sha256',
        'app_appeal_user_' . $user_id,
        wp_salt('auth')
    );
}

function appdb_migrate_employee_appeals_to_custom_table() {
    global $wpdb;

    $p = $wpdb->prefix;
    $table = "{$p}app_appeals";

    if (!appdb_table_exists($table)) {
        return;
    }

    $old_posts = $wpdb->get_results(
        "SELECT ID, post_author, post_title, post_content, post_date
         FROM {$wpdb->posts}
         WHERE post_type = 'employee_appeal'
         ORDER BY ID ASC",
        ARRAY_A
    );

    if (empty($old_posts)) {
        return;
    }

    foreach ($old_posts as $old_post) {
        $legacy_post_id = (int) $old_post['ID'];

        $exists = $wpdb->get_var(
            $wpdb->prepare(
                "SELECT id FROM {$table} WHERE legacy_post_id = %d LIMIT 1",
                $legacy_post_id
            )
        );

        if ($exists) {
            continue;
        }

        $is_anonymous = (int) get_post_meta($legacy_post_id, '_appeal_is_anonymous', true);

        $old_user_id = (int) get_post_meta($legacy_post_id, '_appeal_user_id', true);
        if ($old_user_id <= 0) {
            $old_user_id = (int) $old_post['post_author'];
        }

        $appeal_type = get_post_meta($legacy_post_id, '_appeal_type', true);
        if (!in_array($appeal_type, ['question', 'suggestion', 'complaint'], true)) {
            $appeal_type = 'question';
        }

        $response = (string) get_post_meta($legacy_post_id, '_appeal_response', true);

        $response_date = get_post_meta($legacy_post_id, '_appeal_response_date', true);
        $response_date = $response_date !== '' ? $response_date : null;

        $expected_date = get_post_meta($legacy_post_id, '_appeal_expected_response_date', true);
        $expected_date = $expected_date !== '' ? $expected_date : null;

        $status = get_post_meta($legacy_post_id, '_appeal_status', true);
        if ($status === '') {
            $status = $response !== '' ? 'answered' : 'new';
        }

        $wpdb->insert(
            $table,
            [
                'legacy_post_id'          => $legacy_post_id,
                'user_id'                 => $is_anonymous ? null : $old_user_id,
                'reporter_hash'           => $is_anonymous ? appdb_appeal_reporter_hash($old_user_id) : null,
                'subject'                 => (string) $old_post['post_title'],
                'appeal_type'             => $appeal_type,
                'message'                 => (string) $old_post['post_content'],
                'is_anonymous'            => $is_anonymous,
                'response'                => $response,
                'response_date'           => $response_date,
                'expected_response_date'  => $expected_date,
                'status'                  => $status,
                'created_at'              => !empty($old_post['post_date']) ? $old_post['post_date'] : current_time('mysql'),
                'updated_at'              => null,
            ],
            ['%d','%d','%s','%s','%s','%s','%d','%s','%s','%s','%s','%s','%s',]
        );
    }
}

function appdb_backfill_application_booking_links() {
    global $wpdb;
    $p = $wpdb->prefix;

    $applications_table = "{$p}app_event_applications";
    $bookings_table     = "{$p}app_event_bookings";

    if (!appdb_table_exists($applications_table) || !appdb_table_exists($bookings_table)) {
        return;
    }

    if (!appdb_table_has_column($applications_table, 'booking_id')) {
        return;
    }

    $bookings = $wpdb->get_results(
        "SELECT id, event_id, user_id, created_at
         FROM {$bookings_table}
         WHERE booking_type = 'sport_request'
           AND user_id > 0",
        ARRAY_A
    );

    if (empty($bookings)) {
        return;
    }

    foreach ($bookings as $booking) {
        $application_id = $wpdb->get_var(
            $wpdb->prepare(
                "SELECT id
                 FROM {$applications_table}
                 WHERE booking_id IS NULL
                   AND event_id = %d
                   AND user_id = %d
                   AND status IN ('pending','approved','confirmed')
                 ORDER BY ABS(TIMESTAMPDIFF(SECOND, created_at, %s)) ASC, id DESC
                 LIMIT 1",
                (int) $booking['event_id'],
                (int) $booking['user_id'],
                $booking['created_at']
            )
        );

        if ($application_id) {
            $wpdb->update(
                $applications_table,
                ['booking_id' => (int) $booking['id']],
                ['id' => (int) $application_id],
                ['%d'],
                ['%d']
            );
        }
    }
}

function appdb_backfill_hall_seat_data() {
    global $wpdb;
    $p = $wpdb->prefix;

    $table = "{$p}app_event_hall_seats";
    if (!appdb_table_exists($table)) {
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
            $updates['seat_key'] = 'main-r' . (int) $row['row_no'] . '-s' . (int) $row['seat_no'];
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

function appdb_normalize_seat_key_value($seat_key, $fallback_block_slug = 'main', $fallback_row_no = 0, $fallback_seat_no = 0) {
    $seat_key = trim((string) $seat_key);

    $fallback_block_slug = sanitize_title((string) $fallback_block_slug);
    if ($fallback_block_slug === '') {
        $fallback_block_slug = 'main';
    }

    if (
        preg_match('/^(.+)-r(\d+)-s(\d+)$/u', $seat_key, $m) &&
        sanitize_title((string) $m[1]) !== ''
    ) {
        return sanitize_title((string) $m[1]) . '-r' . (int) $m[2] . '-s' . (int) $m[3];
    }

    if (preg_match('/^-r(\d+)-s(\d+)$/i', $seat_key, $m)) {
        return $fallback_block_slug . '-r' . (int) $m[1] . '-s' . (int) $m[2];
    }

    if (preg_match('/^r(\d+)-s(\d+)$/i', $seat_key, $m)) {
        return $fallback_block_slug . '-r' . (int) $m[1] . '-s' . (int) $m[2];
    }

    if (preg_match('/^(\d+)\s*[-:]\s*(\d+)$/', $seat_key, $m)) {
        return $fallback_block_slug . '-r' . (int) $m[1] . '-s' . (int) $m[2];
    }

    if ($seat_key === '' && (int) $fallback_row_no > 0 && (int) $fallback_seat_no > 0) {
        return $fallback_block_slug . '-r' . (int) $fallback_row_no . '-s' . (int) $fallback_seat_no;
    }

    return $seat_key;
}

function appdb_normalize_legacy_seat_keys() {
    global $wpdb;
    $p = $wpdb->prefix;

    $hall_seats_table    = "{$p}app_event_hall_seats";
    $booking_seats_table = "{$p}app_event_booking_seats";
    $reservations_table  = "{$p}app_event_seat_reservations";
    $events_table        = "{$p}app_events";

    if (appdb_table_exists($hall_seats_table)) {
        $rows = $wpdb->get_results(
            "SELECT id, hall_id, row_no, seat_no, seat_key
             FROM {$hall_seats_table}",
            ARRAY_A
        );

        foreach ((array) $rows as $row) {
            $normalized = appdb_normalize_seat_key_value(
                $row['seat_key'] ?? '',
                'main',
                (int) ($row['row_no'] ?? 0),
                (int) ($row['seat_no'] ?? 0)
            );

            if ($normalized === '' || $normalized === (string) ($row['seat_key'] ?? '')) {
                continue;
            }

            $conflict_id = $wpdb->get_var(
                $wpdb->prepare(
                    "SELECT id
                     FROM {$hall_seats_table}
                     WHERE hall_id = %d
                       AND seat_key = %s
                       AND id != %d
                     LIMIT 1",
                    (int) $row['hall_id'],
                    $normalized,
                    (int) $row['id']
                )
            );

            if ($conflict_id) {
                continue;
            }

            $wpdb->update(
                $hall_seats_table,
                ['seat_key' => $normalized],
                ['id' => (int) $row['id']],
                ['%s'],
                ['%d']
            );
        }
    }

    if (appdb_table_exists($booking_seats_table)) {
        $rows = $wpdb->get_results(
            "SELECT id, event_id, row_no, seat_no, seat_key
             FROM {$booking_seats_table}",
            ARRAY_A
        );

        foreach ((array) $rows as $row) {
            $normalized = appdb_normalize_seat_key_value(
                $row['seat_key'] ?? '',
                'main',
                (int) ($row['row_no'] ?? 0),
                (int) ($row['seat_no'] ?? 0)
            );

            if ($normalized === '' || $normalized === (string) ($row['seat_key'] ?? '')) {
                continue;
            }

            $conflict_id = $wpdb->get_var(
                $wpdb->prepare(
                    "SELECT id
                     FROM {$booking_seats_table}
                     WHERE event_id = %d
                       AND seat_key = %s
                       AND id != %d
                     LIMIT 1",
                    (int) $row['event_id'],
                    $normalized,
                    (int) $row['id']
                )
            );

            if ($conflict_id) {
                continue;
            }

            $wpdb->update(
                $booking_seats_table,
                ['seat_key' => $normalized],
                ['id' => (int) $row['id']],
                ['%s'],
                ['%d']
            );
        }
    }

    if (appdb_table_exists($reservations_table)) {
        $rows = $wpdb->get_results(
            "SELECT id, event_id, seat_key, status
             FROM {$reservations_table}",
            ARRAY_A
        );

        foreach ((array) $rows as $row) {
            $normalized = appdb_normalize_seat_key_value(
                $row['seat_key'] ?? '',
                'main'
            );

            if ($normalized === '' || $normalized === (string) ($row['seat_key'] ?? '')) {
                continue;
            }

            $conflict_id = $wpdb->get_var(
                $wpdb->prepare(
                    "SELECT id
                     FROM {$reservations_table}
                     WHERE event_id = %d
                       AND seat_key = %s
                       AND status = %s
                       AND id != %d
                     LIMIT 1",
                    (int) $row['event_id'],
                    $normalized,
                    (string) $row['status'],
                    (int) $row['id']
                )
            );

            if ($conflict_id) {
                continue;
            }

            $wpdb->update(
                $reservations_table,
                ['seat_key' => $normalized],
                ['id' => (int) $row['id']],
                ['%s'],
                ['%d']
            );
        }
    }

    if (appdb_table_exists($events_table) && appdb_table_has_column($events_table, 'HallSnapshotJson')) {
        $events = $wpdb->get_results(
            "SELECT ID_event, HallSnapshotJson
             FROM {$events_table}
             WHERE HallSnapshotJson IS NOT NULL
               AND HallSnapshotJson != ''",
            ARRAY_A
        );

        foreach ((array) $events as $event) {
            $snapshot = json_decode((string) $event['HallSnapshotJson'], true);

            if (!is_array($snapshot) || empty($snapshot['seats']) || !is_array($snapshot['seats'])) {
                continue;
            }

            $changed = false;

            foreach ($snapshot['seats'] as &$seat) {
                $block_slug = !empty($seat['block_slug'])
                    ? sanitize_title((string) $seat['block_slug'])
                    : '';

                if ($block_slug === '' && !empty($seat['block_name'])) {
                    $block_slug = sanitize_title((string) $seat['block_name']);
                }

                if ($block_slug === '') {
                    $block_slug = 'main';
                }

                $source_row_no = !empty($seat['source_row_no'])
                    ? (int) $seat['source_row_no']
                    : (int) ($seat['row_no'] ?? 0);

                $source_seat_no = !empty($seat['source_seat_no'])
                    ? (int) $seat['source_seat_no']
                    : (int) ($seat['seat_no'] ?? 0);

                $normalized = appdb_normalize_seat_key_value(
                    $seat['seat_key'] ?? '',
                    $block_slug,
                    $source_row_no,
                    $source_seat_no
                );

                if ($normalized !== '' && $normalized !== (string) ($seat['seat_key'] ?? '')) {
                    $seat['seat_key'] = $normalized;
                    $changed = true;
                }

                if (empty($seat['block_slug'])) {
                    $seat['block_slug'] = $block_slug;
                    $changed = true;
                }
            }
            unset($seat);

            if ($changed) {
                $wpdb->update(
                    $events_table,
                    ['HallSnapshotJson' => wp_json_encode($snapshot, JSON_UNESCAPED_UNICODE)],
                    ['ID_event' => (int) $event['ID_event']],
                    ['%s'],
                    ['%d']
                );
            }
        }
    }
}

function appdb_get_fk_delete_rule($constraint_name) {
    global $wpdb;

    $sql = "
        SELECT DELETE_RULE
        FROM information_schema.REFERENTIAL_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = %s
          AND CONSTRAINT_NAME = %s
        LIMIT 1
    ";

    return $wpdb->get_var(
        $wpdb->prepare($sql, DB_NAME, $constraint_name)
    );
}

function appdb_recreate_fk_with_delete_rule($table_name, $constraint_name, $expected_rule, $add_sql) {
    global $wpdb;

    if (!appdb_table_exists($table_name)) {
        return;
    }

    $current_rule = appdb_get_fk_delete_rule($constraint_name);
    $expected_rule = strtoupper((string) $expected_rule);

    if ($current_rule && strtoupper($current_rule) === $expected_rule) {
        return;
    }

    if ($current_rule) {
        $wpdb->query("ALTER TABLE {$table_name} DROP FOREIGN KEY {$constraint_name}");
    }

    $wpdb->query($add_sql);
}

function appdb_parse_csv_numbers_to_array($value) {
    $parts = preg_split('/\s*,\s*/', (string) $value);
    $numbers = [];

    foreach ($parts as $part) {
        if ($part === '' || !is_numeric($part)) {
            continue;
        }

        $numbers[] = (int) $part;
    }

    $numbers = array_values(array_unique(array_filter($numbers, static function ($item) {
        return $item > 0;
    })));

    sort($numbers);

    return $numbers;
}

function appdb_parse_cells_csv_to_list($value) {
    $parts = preg_split('/\s*,\s*/', (string) $value);
    $items = [];

    foreach ($parts as $part) {
        if ($part === '') {
            continue;
        }

        if (preg_match('/^(\d+)\s*[-:]\s*(\d+)$/', $part, $matches)) {
            $items[] = (absint($matches[1])) . '-' . (absint($matches[2]));
        }
    }

    return array_values(array_unique($items));
}

function appdb_get_hall_blocks_from_row(array $hall) {
    $schema = !empty($hall['schema_json']) ? json_decode($hall['schema_json'], true) : [];
    $blocks = [];

    if (is_array($schema) && !empty($schema['blocks']) && is_array($schema['blocks'])) {
        $used = [];

        foreach ($schema['blocks'] as $index => $block) {
            if (!is_array($block)) {
                continue;
            }

            $title = sanitize_text_field($block['title'] ?? $block['name'] ?? ('Блок ' . ($index + 1)));
            $slug = sanitize_title($block['slug'] ?? $title);
            if ($slug === '') {
                $slug = 'block-' . ($index + 1);
            }

            if (isset($used[$slug])) {
                $slug .= '-' . ($index + 1);
            }

            $used[$slug] = true;

            $aisles_after = is_array($block['aisles_after'] ?? null)
                ? array_values(array_unique(array_map('absint', (array) $block['aisles_after'])))
                : appdb_parse_csv_numbers_to_array($block['aisles_after'] ?? '');
            
            $row_aisles_after = is_array($block['row_aisles_after'] ?? null)
                ? array_values(array_unique(array_map('absint', (array) $block['row_aisles_after'])))
                : appdb_parse_csv_numbers_to_array($block['row_aisles_after'] ?? '');

            sort($row_aisles_after);
            sort($aisles_after);

            $hidden_cells = is_array($block['hidden_cells'] ?? null)
                ? array_values(array_unique(array_map('strval', (array) $block['hidden_cells'])))
                : appdb_parse_cells_csv_to_list($block['hidden_cells'] ?? '');

            $disabled_cells = is_array($block['disabled_cells'] ?? null)
                ? array_values(array_unique(array_map('strval', (array) $block['disabled_cells'])))
                : appdb_parse_cells_csv_to_list($block['disabled_cells'] ?? '');

            $sofa_cells = is_array($block['sofa_cells'] ?? null)
                ? array_values(array_unique(array_map('strval', (array) $block['sofa_cells'])))
                : appdb_parse_cells_csv_to_list($block['sofa_cells'] ?? '');

            $blocks[] = [
                'title'          => $title,
                'slug'           => $slug,
                'block_type'     => sanitize_key($block['block_type'] ?? 'hall') ?: 'hall',
                'placement'      => sanitize_key($block['placement'] ?? 'main_center') ?: 'main_center',
                'rows_count'     => max(1, absint($block['rows_count'] ?? 1)),
                'seats_per_row'  => max(1, absint($block['seats_per_row'] ?? 1)),
                'aisles_after'   => $aisles_after,
                'row_aisles_after' => $row_aisles_after,
                'hidden_cells'   => $hidden_cells,
                'disabled_cells' => $disabled_cells,
                'sofa_cells'     => $sofa_cells,
                'sort_order'     => isset($block['sort_order']) ? intval($block['sort_order']) : count($blocks),
            ];
        }
    }

    if (!empty($blocks)) {
        return $blocks;
    }

    return [[
        'title'            => 'Зал',
        'slug'             => 'main',
        'block_type'       => sanitize_key($hall['hall_type'] ?? 'hall') ?: 'hall',
        'placement'        => 'main_center',
        'rows_count'       => max(1, absint($hall['rows_count'] ?? 1)),
        'seats_per_row'    => max(1, absint($hall['seats_per_row'] ?? 1)),
        'aisles_after'     => appdb_parse_csv_numbers_to_array($hall['aisles_after'] ?? ''),
        'row_aisles_after' => [],
        'hidden_cells'     => appdb_parse_cells_csv_to_list($hall['hidden_cells'] ?? ''),
        'disabled_cells'   => appdb_parse_cells_csv_to_list($hall['disabled_cells'] ?? ''),
        'sofa_cells'       => appdb_parse_cells_csv_to_list($hall['sofa_cells'] ?? ''),
        'sort_order'       => 0,
    ]];
}

function appdb_extract_block_slug_from_seat_key($seat_key) {
    $seat_key = (string) $seat_key;

    if (preg_match('/^(.+)-r\d+-s\d+$/u', $seat_key, $matches)) {
        return sanitize_title($matches[1]);
    }

    return 'main';
}

function appdb_refresh_event_snapshots_with_blocks() {
    global $wpdb;
    $p = $wpdb->prefix;

    $events_table = "{$p}app_events";
    if (!appdb_table_exists($events_table)) {
        return;
    }

    $events = $wpdb->get_results(
        "SELECT ID_event, HallID, HallSnapshotJson
         FROM {$events_table}
         WHERE HallID IS NOT NULL AND HallID > 0",
        ARRAY_A
    );

    if (empty($events)) {
        return;
    }

    foreach ($events as $event) {
        $current_snapshot = !empty($event['HallSnapshotJson'])
            ? json_decode($event['HallSnapshotJson'], true)
            : null;

        $has_row_aisles = false;

        if (is_array($current_snapshot) && !empty($current_snapshot['blocks']) && is_array($current_snapshot['blocks'])) {
            foreach ($current_snapshot['blocks'] as $snapshot_block) {
                if (is_array($snapshot_block) && array_key_exists('row_aisles_after', $snapshot_block)) {
                    $has_row_aisles = true;
                    break;
                }
            }
        }

        if ($has_row_aisles) {
            continue;
        }

        $snapshot = appdb_build_hall_snapshot_from_db((int) $event['HallID']);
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

function appdb_build_hall_snapshot_from_db($hall_id) {
    global $wpdb;
    $p = $wpdb->prefix;

    $hall_table = "{$p}app_event_halls";
    $seat_table = "{$p}app_event_hall_seats";

    if (!appdb_table_exists($hall_table) || !appdb_table_exists($seat_table)) {
        return null;
    }

    $hall = $wpdb->get_row(
        $wpdb->prepare("SELECT * FROM {$hall_table} WHERE id = %d LIMIT 1", (int) $hall_id),
        ARRAY_A
    );

    if (!$hall) {
        return null;
    }

    $blocks = appdb_get_hall_blocks_from_row($hall);
    $blocks_by_slug = [];

    foreach ($blocks as $block) {
        $blocks_by_slug[$block['slug']] = $block;
    }

    $seats = $wpdb->get_results(
        $wpdb->prepare(
            "SELECT * FROM {$seat_table} WHERE hall_id = %d ORDER BY sort_order ASC, row_no ASC, seat_no ASC",
            (int) $hall_id
        ),
        ARRAY_A
    );

    $row_counts = [];

    foreach ($seats as $seat) {
        $row_no = (int) $seat['row_no'];

        if (!isset($row_counts[$row_no])) {
            $row_counts[$row_no] = 0;
        }

        $row_counts[$row_no]++;
    }

    $max_visible_seats_in_row = !empty($row_counts) ? max($row_counts) : 0;

    return [
        'hall_id'                  => (int) $hall['id'],
        'hall_name'                => (string) $hall['name'],
        'screen_label'             => (string) ($hall['screen_label'] ?? 'Экран'),
        'rows_count'               => (int) ($hall['rows_count'] ?? 0),
        'seats_per_row'            => (int) ($hall['seats_per_row'] ?? 0),
        'max_visible_seats_in_row' => (int) $max_visible_seats_in_row,
        'aisles_after'             => (string) ($hall['aisles_after'] ?? ''),
        'hidden_cells'             => (string) ($hall['hidden_cells'] ?? ''),
        'disabled_cells'           => (string) ($hall['disabled_cells'] ?? ''),
        'sofa_cells'               => (string) ($hall['sofa_cells'] ?? ''),
        'blocks'                   => array_values($blocks),
        'seats'                    => array_map(static function ($seat) use ($blocks_by_slug) {
            $seat_key = !empty($seat['seat_key'])
                ? (string) $seat['seat_key']
                : ('r' . (int) $seat['row_no'] . '-s' . (int) $seat['seat_no']);

            $block_slug = appdb_extract_block_slug_from_seat_key($seat_key);
            $block = $blocks_by_slug[$block_slug] ?? null;

            $source_position = [
                'row'  => 0,
                'seat' => 0,
            ];

            if (preg_match('/-r(\d+)-s(\d+)$/u', $seat_key, $matches)) {
                $source_position['row']  = (int) $matches[1];
                $source_position['seat'] = (int) $matches[2];
            }

            return [
                'source_hall_seat_id' => (int) $seat['id'],
                'seat_key'            => $seat_key,
                'block_slug'          => $block_slug,
                'block_name'          => $block['title'] ?? 'Зал',
                'row_no'              => (int) $seat['row_no'],
                'row_label'           => (string) $seat['row_label'],
                'seat_no'             => (int) $seat['seat_no'],
                'seat_label'          => (string) $seat['seat_label'],
                'source_row_no'       => (int) $source_position['row'],
                'source_seat_no'      => (int) $source_position['seat'],
                'seat_type'           => (string) $seat['seat_type'],
                'seat_variant'        => !empty($seat['seat_variant']) ? (string) $seat['seat_variant'] : 'seat',
                'seat_group'          => !empty($seat['seat_group']) ? (string) $seat['seat_group'] : null,
                'is_active'           => (int) $seat['is_active'],
                'sort_order'          => (int) $seat['sort_order'],
                'block_type'          => (string) ($block['block_type'] ?? 'main'),
                'placement'           => (string) ($block['placement'] ?? 'main_center'),
            ];
        }, $seats),
    ];
}

function appdb_backfill_event_snapshots() {
    global $wpdb;
    $p = $wpdb->prefix;

    $events_table = "{$p}app_events";
    if (!appdb_table_exists($events_table)) {
        return;
    }

    if (!appdb_table_has_column($events_table, 'HallSnapshotJson')) {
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
        $snapshot = appdb_build_hall_snapshot_from_db((int) $event['HallID']);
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

function appdb_backfill_booking_seat_details() {
    global $wpdb;
    $p = $wpdb->prefix;

    $booking_seats_table = "{$p}app_event_booking_seats";
    $hall_seats_table = "{$p}app_event_hall_seats";

    if (!appdb_table_exists($booking_seats_table) || !appdb_table_exists($hall_seats_table)) {
        return;
    }

    if (!appdb_table_has_column($booking_seats_table, 'seat_key')) {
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

function appdb_add_foreign_keys() {
    global $wpdb;
    $p = $wpdb->prefix;

    appdb_add_fk_if_missing(
        "{$p}app_news_photos",
        'fk_news_photos_news',
        "ALTER TABLE {$p}app_news_photos
            ADD CONSTRAINT fk_news_photos_news
            FOREIGN KEY (ID_News_FK) REFERENCES {$p}app_news(ID_News)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_kb_topics",
        'fk_kb_topic_parent',
        "ALTER TABLE {$p}app_kb_topics
            ADD CONSTRAINT fk_kb_topic_parent
            FOREIGN KEY (parent_id) REFERENCES {$p}app_kb_topics(id)
            ON DELETE SET NULL"
    );

    appdb_add_fk_if_missing(
        "{$p}app_kb_articles",
        'fk_kb_article_topic',
        "ALTER TABLE {$p}app_kb_articles
            ADD CONSTRAINT fk_kb_article_topic
            FOREIGN KEY (topic_id) REFERENCES {$p}app_kb_topics(id)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_kb_article_blocks",
        'fk_kb_block_article',
        "ALTER TABLE {$p}app_kb_article_blocks
            ADD CONSTRAINT fk_kb_block_article
            FOREIGN KEY (article_id) REFERENCES {$p}app_kb_articles(id)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_kb_block_files",
        'fk_kb_block_file_block',
        "ALTER TABLE {$p}app_kb_block_files
            ADD CONSTRAINT fk_kb_block_file_block
            FOREIGN KEY (block_id) REFERENCES {$p}app_kb_article_blocks(id)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_activity_blocks",
        'fk_activity_block_item',
        "ALTER TABLE {$p}app_activity_blocks
            ADD CONSTRAINT fk_activity_block_item
            FOREIGN KEY (item_id) REFERENCES {$p}app_activity_items(id)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_galleries",
        'fk_event_gallery_event',
        "ALTER TABLE {$p}app_event_galleries
            ADD CONSTRAINT fk_event_gallery_event
            FOREIGN KEY (event_id) REFERENCES {$p}app_events(ID_event)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_events",
        'fk_event_hall',
        "ALTER TABLE {$p}app_events
            ADD CONSTRAINT fk_event_hall
            FOREIGN KEY (HallID) REFERENCES {$p}app_event_halls(id)
            ON DELETE SET NULL"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_hall_seats",
        'fk_event_hall_seat_hall',
        "ALTER TABLE {$p}app_event_hall_seats
            ADD CONSTRAINT fk_event_hall_seat_hall
            FOREIGN KEY (hall_id) REFERENCES {$p}app_event_halls(id)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_bookings",
        'fk_event_booking_event',
        "ALTER TABLE {$p}app_event_bookings
            ADD CONSTRAINT fk_event_booking_event
            FOREIGN KEY (event_id) REFERENCES {$p}app_events(ID_event)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_booking_seats",
        'fk_event_booking_seat_booking',
        "ALTER TABLE {$p}app_event_booking_seats
            ADD CONSTRAINT fk_event_booking_seat_booking
            FOREIGN KEY (booking_id) REFERENCES {$p}app_event_bookings(id)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_booking_seats",
        'fk_event_booking_seat_hall',
        "ALTER TABLE {$p}app_event_booking_seats
            ADD CONSTRAINT fk_event_booking_seat_hall
            FOREIGN KEY (hall_seat_id) REFERENCES {$p}app_event_hall_seats(id)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_seat_reservations",
        'fk_event_reservation_event',
        "ALTER TABLE {$p}app_event_seat_reservations
            ADD CONSTRAINT fk_event_reservation_event
            FOREIGN KEY (event_id) REFERENCES {$p}app_events(ID_event)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_seat_reservations",
        'fk_event_reservation_hall_seat',
        "ALTER TABLE {$p}app_event_seat_reservations
            ADD CONSTRAINT fk_event_reservation_hall_seat
            FOREIGN KEY (hall_seat_id) REFERENCES {$p}app_event_hall_seats(id)
            ON DELETE SET NULL"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_applications",
        'fk_event_application_booking',
        "ALTER TABLE {$p}app_event_applications
            ADD CONSTRAINT fk_event_application_booking
            FOREIGN KEY (booking_id) REFERENCES {$p}app_event_bookings(id)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_tickets",
        'fk_event_ticket_event',
        "ALTER TABLE {$p}app_event_tickets
            ADD CONSTRAINT fk_event_ticket_event
            FOREIGN KEY (ID_event_FK) REFERENCES {$p}app_events(ID_event)
            ON DELETE CASCADE"
    );

    appdb_add_fk_if_missing(
        "{$p}app_event_tickets",
        'fk_event_ticket_booking',
        "ALTER TABLE {$p}app_event_tickets
            ADD CONSTRAINT fk_event_ticket_booking
            FOREIGN KEY (ID_booking_FK) REFERENCES {$p}app_event_bookings(id)
            ON DELETE CASCADE"
    );
}

function appdb_seed_event_categories() {
    global $wpdb;
    $p = $wpdb->prefix;
    $table = "{$p}app_event_categories";

    if (!appdb_table_exists($table)) {
        return;
    }

    $count = (int) $wpdb->get_var("SELECT COUNT(*) FROM {$table}");
    if ($count > 0) {
        return;
    }

    $defaults = [
        ['Все события', 'all', 'all', 10],
        ['Походы', 'hiking', 'hiking', 20],
        ['Театры', 'theatre', 'theatre', 30],
        ['Кино', 'cinema', 'cinema', 40],
        ['Спорт', 'sport', 'sport', 50],
        ['Другое', 'other', 'other', 60],
    ];

    foreach ($defaults as $row) {
        $wpdb->insert($table, [
            'name'       => $row[0],
            'slug'       => $row[1],
            'icon_class' => $row[2],
            'sort_order' => $row[3],
            'status'     => 1,
        ], ['%s', '%s', '%s', '%d', '%d']);
    }
}

function appdb_issue_ticket($event_id, $wp_user_id, $booking_id = null, $ticket_label = null) {
    global $wpdb;
    $p = $wpdb->prefix;

    $ticket_code = hash_hmac('sha256', wp_generate_uuid4(), wp_salt('auth'));
    $ticket_code = substr($ticket_code, 0, 32);
    $qr_payload = 'TICKET:' . $ticket_code;

    $data = [
        'ID_event_FK' => (int) $event_id,
        'wp_user_id'  => (int) $wp_user_id,
        'ticket_code' => $ticket_code,
        'qr_payload'  => $qr_payload,
        'TicketLabel' => $ticket_label,
        'Status'      => 1,
        'IsUsed'      => 0,
    ];

    $formats = ['%d', '%d', '%s', '%s', '%s', '%d', '%d'];

    if ($booking_id !== null) {
        $data['ID_booking_FK'] = (int) $booking_id;
        $data = [
            'ID_event_FK'   => (int) $event_id,
            'ID_booking_FK' => (int) $booking_id,
            'wp_user_id'    => (int) $wp_user_id,
            'ticket_code'   => $ticket_code,
            'qr_payload'    => $qr_payload,
            'TicketLabel'   => $ticket_label,
            'Status'        => 1,
            'IsUsed'        => 0,
        ];
        $formats = ['%d', '%d', '%d', '%s', '%s', '%s', '%d', '%d'];
    }

    $wpdb->insert("{$p}app_event_tickets", $data, $formats);

    return [
        'ticket_id'   => (int) $wpdb->insert_id,
        'ticket_code' => $ticket_code,
        'qr_payload'  => $qr_payload,
    ];
}

function appdb_validate_ticket($ticket_code, $mark_used = false) {
    global $wpdb;
    $p = $wpdb->prefix;

    $ticket_code = sanitize_text_field($ticket_code);

    $row = $wpdb->get_row(
        $wpdb->prepare(
            "SELECT * FROM {$p}app_event_tickets WHERE ticket_code = %s LIMIT 1",
            $ticket_code
        ),
        ARRAY_A
    );

    if (!$row) {
        return ['valid' => false, 'reason' => 'NOT_FOUND'];
    }

    if ((int) $row['Status'] !== 1) {
        return ['valid' => false, 'reason' => 'INACTIVE'];
    }

    if ((int) $row['IsUsed'] === 1) {
        return ['valid' => false, 'reason' => 'ALREADY_USED'];
    }

    if ($mark_used) {
        $wpdb->update(
            "{$p}app_event_tickets",
            [
                'IsUsed' => 1,
                'UsedAt' => current_time('mysql'),
            ],
            [
                'ID_ticket' => (int) $row['ID_ticket'],
            ],
            ['%d', '%s'],
            ['%d']
        );
    }

    return [
        'valid'      => true,
        'ticket_id'  => (int) $row['ID_ticket'],
        'event_id'   => (int) $row['ID_event_FK'],
        'booking_id' => isset($row['ID_booking_FK']) ? (int) $row['ID_booking_FK'] : 0,
        'user_id'    => (int) $row['wp_user_id'],
    ];
}

if (!function_exists('appdb_ticket_table_has_column')) {
    function appdb_ticket_table_has_column($table_name, $column_name)
    {
        global $wpdb;

        $found = $wpdb->get_var(
            $wpdb->prepare("SHOW COLUMNS FROM {$table_name} LIKE %s", $column_name)
        );

        return !empty($found);
    }
}

if (!function_exists('appdb_ticket_first_existing_column')) {
    function appdb_ticket_first_existing_column($table_name, array $candidates)
    {
        foreach ($candidates as $candidate) {
            if (appdb_ticket_table_has_column($table_name, $candidate)) {
                return $candidate;
            }
        }

        return null;
    }
}

if (!function_exists('appdb_ticket_format_row_label')) {
    function appdb_ticket_format_row_label($row_label, $row_no = 0)
    {
        $row_label = trim((string) $row_label);

        if ($row_label === '' && (int) $row_no > 0) {
            return (int) $row_no . ' ряд';
        }

        if ($row_label === '') {
            return '';
        }

        if (mb_stripos($row_label, 'ряд', 0, 'UTF-8') !== false) {
            return $row_label;
        }

        return trim($row_label . ' ряд');
    }
}

if (!function_exists('appdb_ticket_format_place_text')) {
    function appdb_ticket_format_place_text($row_label, $seat_label, $row_no = 0, $seat_no = 0)
    {
        $row_label = appdb_ticket_format_row_label($row_label, $row_no);

        $seat_label = trim((string) $seat_label);
        if ($seat_label === '' && (int) $seat_no > 0) {
            $seat_label = (string) ((int) $seat_no);
        }

        if ($row_label === '' && $seat_label === '') {
            return '';
        }

        if ($row_label === '') {
            return $seat_label !== '' ? $seat_label . ' место' : '';
        }

        if ($seat_label === '') {
            return $row_label;
        }

        return $row_label . ', ' . $seat_label . ' место';
    }
}

if (!function_exists('appdb_get_booking_places_label')) {
    function appdb_get_booking_places_label($booking_id, $fallback = '')
    {
        global $wpdb;

        $booking_id = (int) $booking_id;
        if ($booking_id <= 0) {
            return trim((string) $fallback);
        }

        $booking_seats_table = $wpdb->prefix . 'app_event_booking_seats';
        $bookings_table      = $wpdb->prefix . 'app_event_bookings';

        $parts = [];

        $booking_seats_exists = $wpdb->get_var(
            $wpdb->prepare('SHOW TABLES LIKE %s', $booking_seats_table)
        );

        if ($booking_seats_exists === $booking_seats_table) {
            $seat_rows = $wpdb->get_results(
                $wpdb->prepare(
                    "SELECT row_label, row_no, seat_label, seat_no
                     FROM {$booking_seats_table}
                     WHERE booking_id = %d
                     ORDER BY row_no ASC, seat_no ASC, id ASC",
                    $booking_id
                ),
                ARRAY_A
            );

            foreach ((array) $seat_rows as $seat_row) {
                $text = appdb_ticket_format_place_text(
                    (string) ($seat_row['row_label'] ?? ''),
                    (string) ($seat_row['seat_label'] ?? ''),
                    (int) ($seat_row['row_no'] ?? 0),
                    (int) ($seat_row['seat_no'] ?? 0)
                );

                if ($text !== '') {
                    $parts[] = $text;
                }
            }
        }

        if (!empty($parts)) {
            return implode(', ', $parts);
        }

        $bookings_exists = $wpdb->get_var(
            $wpdb->prepare('SHOW TABLES LIKE %s', $bookings_table)
        );

        if ($bookings_exists === $bookings_table) {
            $seat_summary = $wpdb->get_var(
                $wpdb->prepare(
                    "SELECT seat_summary
                     FROM {$bookings_table}
                     WHERE id = %d
                     LIMIT 1",
                    $booking_id
                )
            );

            $seat_summary = trim((string) $seat_summary);
            if ($seat_summary !== '') {
                return preg_replace('/\s*\|\s*/u', ', ', $seat_summary);
            }
        }

        return trim((string) $fallback);
    }
}
