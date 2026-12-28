<?php
/**
 * Plugin Name: App API (Full)
 * Description: Mobile auth (access+refresh) + protected REST API for News, KB, Events, Tickets (custom tables).
 * Version: 1.1.0
 */

defined('ABSPATH') || exit;

$plugin_dir = plugin_dir_path(__FILE__);

require_once $plugin_dir . 'includes/install.php';
require_once $plugin_dir . 'includes/config.php';
require_once $plugin_dir . 'includes/responses.php';
require_once $plugin_dir . 'includes/helpers.php';
require_once $plugin_dir . 'includes/tokens.php';
require_once $plugin_dir . 'includes/auth.php';
require_once $plugin_dir . 'includes/appeals.php';
require_once $plugin_dir . 'includes/news.php';
require_once $plugin_dir . 'includes/knowledge-base.php';
require_once $plugin_dir . 'includes/activity.php';
require_once $plugin_dir . 'includes/events.php';
require_once $plugin_dir . 'includes/preferences.php';
require_once $plugin_dir . 'includes/tickets.php';
require_once $plugin_dir . 'includes/routes.php';

register_activation_hook(__FILE__, 'app_api_install');
