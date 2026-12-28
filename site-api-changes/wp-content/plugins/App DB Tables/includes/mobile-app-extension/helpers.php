<?php
function appdb_mobile_ext_table_exists($table_name) {
    global $wpdb;

    $found = $wpdb->get_var(
        $wpdb->prepare("SHOW TABLES LIKE %s", $table_name)
    );

    return $found === $table_name;
}

function appdb_mobile_ext_table_has_column($table_name, $column_name) {
    global $wpdb;

    if (!appdb_mobile_ext_table_exists($table_name)) {
        return false;
    }

    $found = $wpdb->get_var(
        $wpdb->prepare("SHOW COLUMNS FROM {$table_name} LIKE %s", $column_name)
    );

    return !empty($found);
}

function appdb_mobile_ext_add_column_if_missing($table_name, $column_name, $alter_sql) {
    global $wpdb;

    if (!appdb_mobile_ext_table_exists($table_name)) {
        return;
    }

    if (appdb_mobile_ext_table_has_column($table_name, $column_name)) {
        return;
    }

    $wpdb->query($alter_sql);
}

function appdb_mobile_ext_fk_name_exists($constraint_name) {
    global $wpdb;

    $sql = "
        SELECT CONSTRAINT_NAME
        FROM information_schema.TABLE_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = %s
          AND CONSTRAINT_NAME = %s
          AND CONSTRAINT_TYPE = 'FOREIGN KEY'
        LIMIT 1
    ";

    $result = $wpdb->get_var(
        $wpdb->prepare($sql, DB_NAME, $constraint_name)
    );

    return !empty($result);
}

function appdb_mobile_ext_add_fk_if_missing($table_name, $constraint_name, $alter_sql) {
    global $wpdb;

    if (!appdb_mobile_ext_table_exists($table_name)) {
        return;
    }

    if (appdb_mobile_ext_fk_name_exists($constraint_name)) {
        return;
    }

    $wpdb->query($alter_sql);
}

