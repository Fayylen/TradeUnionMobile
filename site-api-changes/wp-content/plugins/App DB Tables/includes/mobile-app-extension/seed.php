<?php
function appdb_mobile_ext_seed_event_categories() {
    global $wpdb;
    $p = $wpdb->prefix;
    $table = "{$p}app_event_categories";

    if (!appdb_mobile_ext_table_exists($table)) {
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

