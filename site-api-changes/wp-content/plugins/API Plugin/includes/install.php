<?php
function app_api_install() {
  global $wpdb;
  require_once ABSPATH . 'wp-admin/includes/upgrade.php';

  $charset_collate = $wpdb->get_charset_collate();
  $t = $wpdb->prefix . 'app_refresh_tokens';

  $sql = "CREATE TABLE $t (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expires_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked TINYINT(1) NOT NULL DEFAULT 0,
    revoked_at DATETIME NULL,
    user_agent VARCHAR(255) NULL,
    device_id VARCHAR(64) NULL,
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    KEY idx_expires (expires_at),
    KEY idx_revoked (revoked)
  ) $charset_collate;";
  dbDelta($sql);
}
