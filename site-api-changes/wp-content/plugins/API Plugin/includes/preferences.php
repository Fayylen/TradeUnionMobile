<?php
function app_api_pref_categories_list() {
  global $wpdb;

  $table = app_api_table('app_pref_categories');
  $items = $wpdb->get_results(
    "SELECT ID_category, Name, Slug, SortOrder
     FROM $table
     WHERE Status=1
     ORDER BY SortOrder ASC, Name ASC",
    ARRAY_A
  );

  return app_api_ok(['items' => $items]);
}

function app_api_preferences_list(WP_REST_Request $r) {
  global $wpdb;
  [$page, $per, $offset] = app_api_pagination($r);

  $search = app_api_str($r->get_param('search'), 255);
  $category_slug = app_api_str($r->get_param('category_slug'), 200);

  $pref_table = app_api_table('app_preferences');
  $cat_table = app_api_table('app_pref_categories');

  $where = ["p.Status=1"];
  $params = [];

  if ($category_slug !== '' && $category_slug !== 'all') {
    $where[] = "c.Slug=%s";
    $params[] = $category_slug;
  }

  if ($search !== '') {
    $where[] = "(p.Title LIKE %s OR p.Description LIKE %s)";
    $like = '%' . $wpdb->esc_like($search) . '%';
    $params[] = $like;
    $params[] = $like;
  }

  $where_sql = implode(' AND ', $where);

  $count_sql = "
    SELECT COUNT(*)
    FROM $pref_table p
    LEFT JOIN $cat_table c ON c.ID_category = p.ID_category_FK
    WHERE $where_sql
  ";

  $items_sql = "
    SELECT
      p.ID_preference,
      p.Title,
      p.Description,
      p.ExternalPhoto,
      p.LinkUrl,
      p.SortOrder,
      p.CreatedAt,
      c.ID_category,
      c.Name AS CategoryName,
      c.Slug AS CategorySlug
    FROM $pref_table p
    LEFT JOIN $cat_table c ON c.ID_category = p.ID_category_FK
    WHERE $where_sql
    ORDER BY p.SortOrder ASC, p.CreatedAt DESC
    LIMIT %d OFFSET %d
  ";

  $total = (int) (
    empty($params)
      ? $wpdb->get_var($count_sql)
      : $wpdb->get_var($wpdb->prepare($count_sql, $params))
  );

  $items_params = array_merge($params, [$per, $offset]);
  $items = $wpdb->get_results($wpdb->prepare($items_sql, $items_params), ARRAY_A);

  foreach ($items as &$item) {
    $photos = app_api_preference_images((int) $item['ID_preference'], $item['ExternalPhoto'] ?? null);
    $item['photos'] = $photos;
    $item['cover_photo'] = !empty($photos) ? $photos[0] : null;
  }
  unset($item);

  return app_api_ok([
    'page' => $page,
    'per_page' => $per,
    'total' => $total,
    'items' => $items,
  ]);
}

function app_api_preference_images($preference_id, $external_photo = null) {
  global $wpdb;

  $images = [];
  $external_photo = trim((string) $external_photo);
  if ($external_photo !== '') {
    $images[] = $external_photo;
  }

  $photos_table = app_api_table('app_preference_photos');
  if ($wpdb->get_var("SHOW TABLES LIKE '{$photos_table}'") === $photos_table) {
    $photo_rows = $wpdb->get_col($wpdb->prepare(
      "SELECT Photo FROM $photos_table WHERE ID_preference_FK=%d ORDER BY Id_photo ASC",
      (int) $preference_id
    ));

    foreach ($photo_rows as $photo_url) {
      $photo_url = trim((string) $photo_url);
      if ($photo_url !== '') {
        $images[] = $photo_url;
      }
    }
  }

  return array_values(array_unique($images));
}

function app_api_event_images($event_id, $external_photo = null, $banner_photo = null) {
  global $wpdb;

  $images = [];
  $banner_photo = trim((string) $banner_photo);
  if ($banner_photo !== '') {
    $images[] = $banner_photo;
  }
  $external_photo = trim((string) $external_photo);
  if ($external_photo !== '') {
    $images[] = $external_photo;
  }

  $gallery_table = app_api_table('app_event_galleries');
  $gallery_rows = $wpdb->get_col($wpdb->prepare(
    "SELECT image_url FROM $gallery_table WHERE event_id=%d ORDER BY sort_order ASC, id ASC",
    (int) $event_id
  ));

  if (!empty($gallery_rows)) {
    foreach ($gallery_rows as $image_url) {
      $image_url = trim((string) $image_url);
      if ($image_url !== '') {
        $images[] = $image_url;
      }
    }
  }

  return array_values(array_unique($images));
}


function app_api_events_create(WP_REST_Request $r) {
  global $wpdb;
  $t = app_api_table('app_events');

  $name = app_api_str($r->get_param('name'), 255);
  $eventDate = app_api_str($r->get_param('eventDate'), 50); // "YYYY-MM-DD HH:MM:SS"
  $place = app_api_str($r->get_param('place'), 255);
  $capacity = max(0, app_api_int($r->get_param('capacity'), 0));
  $price = $r->get_param('ticketPrice');
  $price = is_numeric($price) ? (float)$price : 0.0;
  $status = app_api_int($r->get_param('status'), 1);

  if ($name === '' || $eventDate === '' || $place === '') return app_api_err('NAME_DATE_PLACE_REQUIRED', 422);

  $ok = $wpdb->insert($t, [
    'Name' => $name,
    'EventDate' => $eventDate,
    'Place' => $place,
    'Capacity' => $capacity,
    'TicketPrice' => $price,
    'Status' => $status,
    'CreatedAt' => current_time('mysql'),
  ], ['%s','%s','%s','%d','%f','%d','%s']);

  if (!$ok) return app_api_err('DB_INSERT_FAILED', 500);
  return app_api_ok(['id' => (int)$wpdb->insert_id], 201);
}

function app_api_events_update(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];
  $t = app_api_table('app_events');

  $exists = (int)$wpdb->get_var($wpdb->prepare("SELECT COUNT(*) FROM $t WHERE ID_event=%d", $id));
  if (!$exists) return app_api_err('EVENT_NOT_FOUND', 404);

  $data = [];
  $fmt  = [];

  if ($r->get_param('name') !== null)      { $data['Name'] = app_api_str($r->get_param('name'), 255); $fmt[] = '%s'; }
  if ($r->get_param('eventDate') !== null) { $data['EventDate'] = app_api_str($r->get_param('eventDate'), 50); $fmt[] = '%s'; }
  if ($r->get_param('place') !== null)     { $data['Place'] = app_api_str($r->get_param('place'), 255); $fmt[] = '%s'; }
  if ($r->get_param('capacity') !== null)  { $data['Capacity'] = max(0, app_api_int($r->get_param('capacity'), 0)); $fmt[] = '%d'; }
  if ($r->get_param('ticketPrice') !== null) {
    $price = $r->get_param('ticketPrice');
    $data['TicketPrice'] = is_numeric($price) ? (float)$price : 0.0;
    $fmt[] = '%f';
  }
  if ($r->get_param('status') !== null)    { $data['Status'] = app_api_int($r->get_param('status'), 1); $fmt[] = '%d'; }

  if (!$data) return app_api_err('NO_FIELDS', 422);

  $ok = $wpdb->update($t, $data, ['ID_event' => $id], $fmt, ['%d']);
  if ($ok === false) return app_api_err('DB_UPDATE_FAILED', 500);

  return app_api_ok(['updated' => true]);
}

function app_api_events_delete(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];
  $t = app_api_table('app_events');

  $ok = $wpdb->delete($t, ['ID_event' => $id], ['%d']);
  if (!$ok) return app_api_err('EVENT_NOT_FOUND_OR_NOT_DELETED', 404);

  return app_api_ok(['deleted' => true]);
}
