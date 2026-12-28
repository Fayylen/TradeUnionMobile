<?php
defined('ABSPATH') || exit;

if (!defined('APPDB_MOBILE_EXT_SCHEMA_VERSION')) {
    define('APPDB_MOBILE_EXT_SCHEMA_VERSION', '1.2.0');
}

$appdb_mobile_ext_dir = __DIR__ . '/';

require_once $appdb_mobile_ext_dir . 'helpers.php';
require_once $appdb_mobile_ext_dir . 'schema.php';
require_once $appdb_mobile_ext_dir . 'migrations.php';
require_once $appdb_mobile_ext_dir . 'backfill.php';
require_once $appdb_mobile_ext_dir . 'foreign-keys.php';
require_once $appdb_mobile_ext_dir . 'seed.php';
require_once $appdb_mobile_ext_dir . 'tickets.php';
require_once $appdb_mobile_ext_dir . 'lifecycle.php';

add_action('plugins_loaded', 'appdb_mobile_ext_maybe_upgrade', 20);
