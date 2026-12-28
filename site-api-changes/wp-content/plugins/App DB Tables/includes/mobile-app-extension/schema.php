<?php
function appdb_mobile_ext_create_tables() {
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

    // KB
    $sql[] = "CREATE TABLE {$p}app_kb (
        ID_KB BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        Title VARCHAR(255) NOT NULL,
        Text LONGTEXT NOT NULL,
        CreatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        Status TINYINT(1) NOT NULL DEFAULT 1,
        PRIMARY KEY (ID_KB),
        KEY idx_status_created (Status, CreatedAt)
    ) $charset_collate;";

    $sql[] = "CREATE TABLE {$p}app_kb_photos (
        Id_photo BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        Photo VARCHAR(500) NOT NULL,
        ID_KB_FK BIGINT UNSIGNED NOT NULL,
        PRIMARY KEY (Id_photo),
        KEY idx_kb_fk (ID_KB_FK)
    ) $charset_collate;";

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
        card_is_tall TINYINT(1) NOT NULL DEFAULT 0,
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
        user_id BIGINT UNSIGNED NOT NULL,
        seat_key VARCHAR(120) NOT NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'active',
        expires_at DATETIME NOT NULL,
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (id),
        UNIQUE KEY uq_event_seat_reservation (event_id, seat_key),
        KEY idx_user_status (user_id, status),
        KEY idx_expires (expires_at)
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

    foreach ($sql as $query) {
        dbDelta($query);
    }

    appdb_mobile_ext_add_foreign_keys();
    appdb_mobile_ext_seed_event_categories();
}

