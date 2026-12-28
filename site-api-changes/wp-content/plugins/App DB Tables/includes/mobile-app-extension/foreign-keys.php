<?php
function appdb_mobile_ext_add_foreign_keys() {
    global $wpdb;
    $p = $wpdb->prefix;

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_news_photos",
        'fk_news_photos_news',
        "ALTER TABLE {$p}app_news_photos
            ADD CONSTRAINT fk_news_photos_news
            FOREIGN KEY (ID_News_FK) REFERENCES {$p}app_news(ID_News)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_kb_photos",
        'fk_kb_photos_kb',
        "ALTER TABLE {$p}app_kb_photos
            ADD CONSTRAINT fk_kb_photos_kb
            FOREIGN KEY (ID_KB_FK) REFERENCES {$p}app_kb(ID_KB)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_kb_articles",
        'fk_kb_article_topic',
        "ALTER TABLE {$p}app_kb_articles
            ADD CONSTRAINT fk_kb_article_topic
            FOREIGN KEY (topic_id) REFERENCES {$p}app_kb_topics(id)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_kb_article_blocks",
        'fk_kb_block_article',
        "ALTER TABLE {$p}app_kb_article_blocks
            ADD CONSTRAINT fk_kb_block_article
            FOREIGN KEY (article_id) REFERENCES {$p}app_kb_articles(id)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_kb_block_files",
        'fk_kb_block_file_block',
        "ALTER TABLE {$p}app_kb_block_files
            ADD CONSTRAINT fk_kb_block_file_block
            FOREIGN KEY (block_id) REFERENCES {$p}app_kb_article_blocks(id)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_activity_blocks",
        'fk_activity_block_item',
        "ALTER TABLE {$p}app_activity_blocks
            ADD CONSTRAINT fk_activity_block_item
            FOREIGN KEY (item_id) REFERENCES {$p}app_activity_items(id)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_event_galleries",
        'fk_event_gallery_event',
        "ALTER TABLE {$p}app_event_galleries
            ADD CONSTRAINT fk_event_gallery_event
            FOREIGN KEY (event_id) REFERENCES {$p}app_events(ID_event)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_events",
        'fk_event_hall',
        "ALTER TABLE {$p}app_events
            ADD CONSTRAINT fk_event_hall
            FOREIGN KEY (HallID) REFERENCES {$p}app_event_halls(id)
            ON DELETE SET NULL"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_event_hall_seats",
        'fk_event_hall_seat_hall',
        "ALTER TABLE {$p}app_event_hall_seats
            ADD CONSTRAINT fk_event_hall_seat_hall
            FOREIGN KEY (hall_id) REFERENCES {$p}app_event_halls(id)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_event_bookings",
        'fk_event_booking_event',
        "ALTER TABLE {$p}app_event_bookings
            ADD CONSTRAINT fk_event_booking_event
            FOREIGN KEY (event_id) REFERENCES {$p}app_events(ID_event)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_event_booking_seats",
        'fk_event_booking_seat_booking',
        "ALTER TABLE {$p}app_event_booking_seats
            ADD CONSTRAINT fk_event_booking_seat_booking
            FOREIGN KEY (booking_id) REFERENCES {$p}app_event_bookings(id)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_event_booking_seats",
        'fk_event_booking_seat_hall',
        "ALTER TABLE {$p}app_event_booking_seats
            ADD CONSTRAINT fk_event_booking_seat_hall
            FOREIGN KEY (hall_seat_id) REFERENCES {$p}app_event_hall_seats(id)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_event_tickets",
        'fk_event_ticket_event',
        "ALTER TABLE {$p}app_event_tickets
            ADD CONSTRAINT fk_event_ticket_event
            FOREIGN KEY (ID_event_FK) REFERENCES {$p}app_events(ID_event)
            ON DELETE CASCADE"
    );

    appdb_mobile_ext_add_fk_if_missing(
        "{$p}app_event_tickets",
        'fk_event_ticket_booking',
        "ALTER TABLE {$p}app_event_tickets
            ADD CONSTRAINT fk_event_ticket_booking
            FOREIGN KEY (ID_booking_FK) REFERENCES {$p}app_event_bookings(id)
            ON DELETE SET NULL"
    );
}

