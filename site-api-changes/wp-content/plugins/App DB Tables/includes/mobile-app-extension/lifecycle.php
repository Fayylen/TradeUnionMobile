<?php
function appdb_mobile_ext_activate_plugin() {
    appdb_mobile_ext_create_tables();
    appdb_mobile_ext_run_incremental_migrations('0.0.0');
    update_option('appdb_mobile_ext_schema_version', APPDB_MOBILE_EXT_SCHEMA_VERSION);
}

function appdb_mobile_ext_maybe_upgrade() {
    $installed = get_option('appdb_mobile_ext_schema_version', '1.1.1');

    if (version_compare($installed, APPDB_MOBILE_EXT_SCHEMA_VERSION, '<')) {
        appdb_mobile_ext_create_tables();
        appdb_mobile_ext_run_incremental_migrations($installed);
        update_option('appdb_mobile_ext_schema_version', APPDB_MOBILE_EXT_SCHEMA_VERSION);
    }
}

