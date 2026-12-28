<?php
function app_api_news_list(WP_REST_Request $r) {
  global $wpdb;
  [$page, $per, $offset] = app_api_pagination($r);
  $user = app_api_current_user_from_access_optional();
  $is_authorized = (bool) ($user && !empty($user->ID));

  $status = $r->get_param('status');
  $status = ($status === null) ? null : app_api_int($status);

  $t = app_api_table('app_news');
  $audiences = $is_authorized ? ['all', 'auth'] : ['all'];
  $audience_placeholders = implode(',', array_fill(0, count($audiences), '%s'));

  if ($status === null) {
    $items = $wpdb->get_results($wpdb->prepare(
      "SELECT ID_News, Title, Text, ExternalPhoto, CreatedAt, Status, Audience
       FROM $t
       WHERE Audience IN ($audience_placeholders)
       ORDER BY CreatedAt DESC
       LIMIT %d OFFSET %d",
      array_merge($audiences, [$per, $offset])
    ), ARRAY_A);
    $total = (int)$wpdb->get_var($wpdb->prepare(
      "SELECT COUNT(*) FROM $t WHERE Audience IN ($audience_placeholders)",
      $audiences
    ));
  } else {
    $items = $wpdb->get_results($wpdb->prepare(
      "SELECT ID_News, Title, Text, ExternalPhoto, CreatedAt, Status, Audience
       FROM $t
       WHERE Status=%d AND Audience IN ($audience_placeholders)
       ORDER BY CreatedAt DESC
       LIMIT %d OFFSET %d",
      array_merge([$status], $audiences, [$per, $offset])
    ), ARRAY_A);
    $total = (int)$wpdb->get_var($wpdb->prepare(
      "SELECT COUNT(*) FROM $t WHERE Status=%d AND Audience IN ($audience_placeholders)",
      array_merge([$status], $audiences)
    ));
  }

  return app_api_ok([
    'page' => $page,
    'per_page' => $per,
    'total' => $total,
    'items' => $items,
  ]);
}

function app_api_news_get(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];
  $user = app_api_current_user_from_access_optional();
  $is_authorized = (bool) ($user && !empty($user->ID));

  $t = app_api_table('app_news');
  $row = $wpdb->get_row($wpdb->prepare(
    "SELECT ID_News, Title, Text, ExternalPhoto, CreatedAt, Status, Audience FROM $t WHERE ID_News=%d LIMIT 1",
    $id
  ), ARRAY_A);

  if (!$row) return app_api_err('NEWS_NOT_FOUND', 404);
  if (($row['Audience'] ?? 'all') === 'auth' && !$is_authorized) return app_api_err('NEWS_NOT_FOUND', 404);

  $tp = app_api_table('app_news_photos');
  $photos = $wpdb->get_results($wpdb->prepare(
    "SELECT Id_photo, Photo FROM $tp WHERE ID_News_FK=%d ORDER BY Id_photo ASC",
    $id
  ), ARRAY_A);

  $row['photos'] = $photos;
  return app_api_ok($row);
}

function app_api_news_create(WP_REST_Request $r) {
  global $wpdb;
  $t = app_api_table('app_news');

  $title = app_api_str($r->get_param('title'), 255);
  $text  = app_api_str($r->get_param('text'), 200000);
  $external = app_api_str($r->get_param('externalPhoto'), 500);
  $status = app_api_int($r->get_param('status'), 1);

  if ($title === '' || $text === '') return app_api_err('TITLE_AND_TEXT_REQUIRED', 422);

  $ok = $wpdb->insert($t, [
    'Title' => $title,
    'Text' => $text,
    'ExternalPhoto' => ($external === '' ? null : $external),
    'CreatedAt' => current_time('mysql'),
    'Status' => $status,
  ], ['%s','%s','%s','%s','%d']);

  if (!$ok) return app_api_err('DB_INSERT_FAILED', 500);
  return app_api_ok(['id' => (int)$wpdb->insert_id], 201);
}

function app_api_news_update(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];
  $t = app_api_table('app_news');

  $exists = (int)$wpdb->get_var($wpdb->prepare("SELECT COUNT(*) FROM $t WHERE ID_News=%d", $id));
  if (!$exists) return app_api_err('NEWS_NOT_FOUND', 404);

  $data = [];
  $fmt  = [];

  if ($r->get_param('title') !== null) { $data['Title'] = app_api_str($r->get_param('title'), 255); $fmt[] = '%s'; }
  if ($r->get_param('text') !== null)  { $data['Text']  = app_api_str($r->get_param('text'), 200000); $fmt[] = '%s'; }
  if ($r->get_param('externalPhoto') !== null) { $data['ExternalPhoto'] = app_api_str($r->get_param('externalPhoto'), 500); $fmt[] = '%s'; }
  if ($r->get_param('status') !== null) { $data['Status'] = app_api_int($r->get_param('status'), 1); $fmt[] = '%d'; }

  if (!$data) return app_api_err('NO_FIELDS', 422);

  $ok = $wpdb->update($t, $data, ['ID_News' => $id], $fmt, ['%d']);
  if ($ok === false) return app_api_err('DB_UPDATE_FAILED', 500);

  return app_api_ok(['updated' => true]);
}

function app_api_news_delete(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];
  $t = app_api_table('app_news');

  $ok = $wpdb->delete($t, ['ID_News' => $id], ['%d']);
  if (!$ok) return app_api_err('NEWS_NOT_FOUND_OR_NOT_DELETED', 404);

  return app_api_ok(['deleted' => true]);
}


function app_api_news_photos_list(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];

  $tp = app_api_table('app_news_photos');
  $photos = $wpdb->get_results($wpdb->prepare(
    "SELECT Id_photo, Photo FROM $tp WHERE ID_News_FK=%d ORDER BY Id_photo ASC",
    $id
  ), ARRAY_A);

  return app_api_ok(['news_id' => $id, 'photos' => $photos]);
}

function app_api_news_photo_add(WP_REST_Request $r) {
  global $wpdb;
  $news_id = (int)$r['id'];
  $photo = app_api_str($r->get_param('photo'), 500);
  if ($photo === '') return app_api_err('PHOTO_REQUIRED', 422);

  $tnews = app_api_table('app_news');
  $exists = (int)$wpdb->get_var($wpdb->prepare("SELECT COUNT(*) FROM $tnews WHERE ID_News=%d", $news_id));
  if (!$exists) return app_api_err('NEWS_NOT_FOUND', 404);

  $tp = app_api_table('app_news_photos');
  $ok = $wpdb->insert($tp, [
    'Photo' => $photo,
    'ID_News_FK' => $news_id,
  ], ['%s','%d']);

  if (!$ok) return app_api_err('DB_INSERT_FAILED', 500);
  return app_api_ok(['photo_id' => (int)$wpdb->insert_id], 201);
}

function app_api_news_photo_delete(WP_REST_Request $r) {
  global $wpdb;
  $photo_id = (int)$r['photo_id'];
  $tp = app_api_table('app_news_photos');

  $ok = $wpdb->delete($tp, ['Id_photo' => $photo_id], ['%d']);
  if (!$ok) return app_api_err('PHOTO_NOT_FOUND', 404);

  return app_api_ok(['deleted' => true]);
}
