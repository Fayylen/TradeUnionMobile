<?php
function app_api_kb_topics_source() {
  $topics_table = app_api_table('app_kb_topics');
  if (app_api_table_exists($topics_table)) {
    return $topics_table;
  }

  return app_api_table('app_kb');
}

function app_api_kb_pick_column($columns, $candidates) {
  $by_lower = [];
  foreach ($columns as $column) {
    $by_lower[strtolower($column)] = $column;
  }
  foreach ($candidates as $candidate) {
    $key = strtolower($candidate);
    if (isset($by_lower[$key])) {
      return $by_lower[$key];
    }
  }
  return null;
}

function app_api_kb_schema($table) {
  $columns = app_api_table_columns($table);
  return [
    'id' => app_api_kb_pick_column($columns, ['ID_KB_topic', 'ID_KB_Topic', 'ID_topic', 'ID_Topic', 'id', 'ID_KB', 'ID']),
    'title' => app_api_kb_pick_column($columns, ['Title', 'Name', 'TopicTitle', 'Topic', 'Header', 'title', 'name']),
    'text' => app_api_kb_pick_column($columns, ['Text', 'Content', 'Description', 'Body', 'TopicText', 'ShortDescription', 'FullDescription']),
    'status' => app_api_kb_pick_column($columns, ['Status', 'IsActive', 'Active', 'status']),
    'created' => app_api_kb_pick_column($columns, ['CreatedAt', 'Created_at', 'created_at', 'DateCreate', 'UpdatedAt', 'updated_at']),
    'parent' => app_api_kb_pick_column($columns, ['ParentID', 'ParentId', 'parent_id', 'ID_parent', 'ID_Parent_FK']),
  ];
}

function app_api_kb_select_expr($column, $alias, $fallback_sql = "''") {
  if (!$column) {
    return $fallback_sql . ' AS ' . $alias;
  }
  return '`' . str_replace('`', '``', $column) . '` AS ' . $alias;
}

function app_api_kb_normalize_rows($rows) {
  $items = [];
  foreach ($rows as $row) {
    $items[] = [
      'ID_KB' => (int) ($row['ID_KB'] ?? 0),
      'Title' => (string) ($row['Title'] ?? ''),
      'Text' => (string) ($row['Text'] ?? ''),
      'CreatedAt' => !empty($row['CreatedAt']) ? (string) $row['CreatedAt'] : null,
      'Status' => isset($row['Status']) ? (int) $row['Status'] : 1,
      'ParentID' => isset($row['ParentID']) ? (int) $row['ParentID'] : null,
    ];
  }
  return $items;
}

function app_api_kb_text_is_broken($value) {
  $value = trim((string) $value);
  if ($value === '') return true;
  $without_noise = preg_replace('/[\?\s\.\,\-\:\;\!\(\)]+/u', '', $value);
  return $without_noise === '';
}

function app_api_kb_title_from_slug($slug) {
  $decoded = rawurldecode((string) $slug);
  $decoded = str_replace(['-', '_'], ' ', $decoded);
  $decoded = preg_replace('/\s+/u', ' ', trim($decoded));
  if ($decoded === '') return '';
  return function_exists('mb_convert_case')
    ? mb_convert_case($decoded, MB_CASE_TITLE, 'UTF-8')
    : ucfirst($decoded);
}

function app_api_kb_text_or_slug($value, $slug, $fallback = '') {
  if (!app_api_kb_text_is_broken($value)) {
    return (string) $value;
  }
  $from_slug = app_api_kb_title_from_slug($slug);
  return $from_slug !== '' ? $from_slug : $fallback;
}

function app_api_kb_append_labeled_url(&$parts, $label, $url) {
  $url = app_api_kb_normalize_media_url($url);
  if ($url === '') return;
  foreach ($parts as $part) {
    if (strpos((string) $part, $url) !== false) {
      return;
    }
  }
  $label = trim((string) $label);
  $parts[] = $label !== '' ? ($label . "\n" . $url) : $url;
}

function app_api_kb_normalize_media_url($url) {
  $url = trim((string) $url);
  if ($url === '') return;
  if (strpos($url, '//') === 0) {
    $url = is_ssl() ? 'https:' . $url : 'http:' . $url;
  } elseif (strpos($url, '/wp-content/') === 0) {
    $url = home_url($url);
  } elseif (strpos($url, 'wp-content/') === 0) {
    $url = home_url('/' . $url);
  }
  return preg_match('#^https?://#i', $url) ? $url : '';
}

function app_api_kb_urls_from_value($value) {
  if ($value === null || $value === '') return [];
  if (is_array($value)) {
    $result = [];
    foreach ($value as $item) {
      $result = array_merge($result, app_api_kb_urls_from_value($item));
    }
    return array_values(array_unique($result));
  }

  $text = trim((string) $value);
  if ($text === '') return [];

  $decoded = json_decode($text, true);
  if (is_array($decoded)) {
    return app_api_kb_urls_from_value($decoded);
  }

  $urls = [];
  if (preg_match_all('#(?:https?:)?//[^\s<>"\'\]\)]+|/?wp-content/[^\s<>"\'\]\)]+#iu', $text, $matches)) {
    foreach ($matches[0] as $url) {
      $urls[] = trim((string) $url, " \t\n\r\0\x0B.,;");
    }
  }
  return array_values(array_unique($urls));
}

function app_api_kb_append_row_urls(&$parts, array $row, $fallback_label) {
  foreach ($row as $key => $value) {
    $key_text = strtolower((string) $key);
    if (in_array($key_text, ['id', 'article_id', 'block_id', 'sort_order', 'status'], true)) {
      continue;
    }
    if (is_numeric($value) && preg_match('/(attachment|media|file).*id|id.*(attachment|media|file)/', $key_text)) {
      $attachment_url = wp_get_attachment_url((int) $value);
      if ($attachment_url) {
        app_api_kb_append_labeled_url($parts, $fallback_label, $attachment_url);
      }
      continue;
    }
    foreach (app_api_kb_urls_from_value($value) as $url) {
      app_api_kb_append_labeled_url($parts, $fallback_label, $url);
    }
  }
}

function app_api_kb_media_kind($block_type, $url, $fallback = 'file') {
  $block_type = strtolower(trim((string) $block_type));
  $path = strtolower(parse_url((string) $url, PHP_URL_PATH) ?: (string) $url);

  if (in_array($block_type, ['video', 'youtube', 'rutube', 'vkvideo'], true)) return 'video';
  if (in_array($block_type, ['image', 'photo', 'gallery'], true)) return 'image';
  if (preg_match('/\.(mp4|webm|mov|m4v)$/i', $path)) return 'video';
  if (preg_match('/\.(jpg|jpeg|png|webp|gif)$/i', $path)) return 'image';
  return $fallback;
}

function app_api_kb_file_name_from_url($url) {
  $path = parse_url((string) $url, PHP_URL_PATH);
  $name = $path ? basename($path) : '';
  $name = rawurldecode((string) $name);
  return $name !== '' ? $name : null;
}

function app_api_kb_push_media_block(&$blocks, &$media, &$seen, $type, $label, $url, $file_name = null, $sort_order = 0) {
  $url = app_api_kb_normalize_media_url($url);
  if ($url === '') return;

  $key = strtolower($type . ':' . $url);
  if (isset($seen[$key])) return;
  $seen[$key] = true;

  $file_name = trim((string) ($file_name ?: app_api_kb_file_name_from_url($url)));
  $label = trim((string) $label);
  if ($label === '') {
    $label = $file_name !== '' ? $file_name : ($type === 'video' ? 'Видео' : ($type === 'image' ? 'Изображение' : 'Файл'));
  }

  $item = [
    'type' => $type,
    'label' => $label,
    'url' => $url,
    'file_name' => $file_name !== '' ? $file_name : null,
    'sort_order' => (int) $sort_order,
  ];

  $blocks[] = $item;
  $media[] = $item;
}

function app_api_kb_article_content_payload(array $article, array $blocks_by_article, array $files_by_block) {
  $article_id = (int) $article['id'];
  $blocks = [];
  $media = [];
  $seen_media = [];
  $text_parts = [];

  $lead = app_api_kb_text_or_slug($article['lead_text'] ?? '', '', '');
  if ($lead !== '') {
    $blocks[] = ['type' => 'text', 'text' => $lead];
    $text_parts[] = $lead;
  }

  foreach ($blocks_by_article[$article_id] ?? [] as $block) {
    $block_type = strtolower(trim((string) ($block['block_type'] ?? '')));
    $title = app_api_kb_text_or_slug($block['title'] ?? '', '', '');
    $content = app_api_kb_text_or_slug($block['content'] ?? '', '', '');
    $has_media = app_api_kb_normalize_media_url($block['media_url'] ?? '') !== ''
      || app_api_kb_normalize_media_url($block['embed_url'] ?? '') !== ''
      || !empty($files_by_block[(int) $block['id']]);

    $text = trim(implode("\n\n", array_values(array_filter([
      (!$has_media && $title !== '') ? $title : '',
      $content,
    ]))));
    if ($text !== '') {
      $blocks[] = ['type' => 'text', 'text' => $text];
      $text_parts[] = $text;
    }

    foreach (['media_url', 'embed_url'] as $url_key) {
      $url = $block[$url_key] ?? '';
      $type = app_api_kb_media_kind($block_type, $url, $block_type === 'file' ? 'file' : 'file');
      app_api_kb_push_media_block(
        $blocks,
        $media,
        $seen_media,
        $type,
        $title,
        $url,
        $block['media_file_name'] ?? null,
        $block['sort_order'] ?? 0
      );
    }

    foreach ($files_by_block[(int) $block['id']] ?? [] as $file) {
      $file_url = $file['file_url'] ?? '';
      $type = app_api_kb_media_kind('file', $file_url, 'file');
      app_api_kb_push_media_block(
        $blocks,
        $media,
        $seen_media,
        $type,
        $file['file_title'] ?? ($file['file_name'] ?? ''),
        $file_url,
        $file['file_name'] ?? null,
        $file['sort_order'] ?? 0
      );
    }
  }

  return [
    'text' => app_api_kb_text_is_broken(implode("\n\n", $text_parts)) ? '' : implode("\n\n", $text_parts),
    'blocks' => $blocks,
    'media' => $media,
  ];
}

function app_api_kb_article_parts(array $article, array $blocks_by_article, array $files_by_block, $topic_title = '') {
  return app_api_kb_article_content_payload($article, $blocks_by_article, $files_by_block)['text'];
}

function app_api_kb_modern_items($page, $per, $offset, $status) {
  global $wpdb;
  $topics_table = app_api_table('app_kb_topics');
  $articles_table = app_api_table('app_kb_articles');
  if (!app_api_table_exists($topics_table) || !app_api_table_exists($articles_table)) {
    return null;
  }

  $status_sql = $status === null ? '' : ' WHERE status=%d';
  $status_args = $status === null ? [] : [$status];
  $topics = $wpdb->get_results(
    $status_args
      ? $wpdb->prepare("SELECT * FROM $topics_table$status_sql ORDER BY parent_id ASC, sort_order ASC, id ASC", $status_args)
      : "SELECT * FROM $topics_table ORDER BY parent_id ASC, sort_order ASC, id ASC",
    ARRAY_A
  );
  $articles = $wpdb->get_results(
    $status_args
      ? $wpdb->prepare("SELECT * FROM $articles_table$status_sql ORDER BY topic_id ASC, sort_order ASC, id ASC", $status_args)
      : "SELECT * FROM $articles_table ORDER BY topic_id ASC, sort_order ASC, id ASC",
    ARRAY_A
  );

  $topic_titles = [];
  foreach ($topics as $topic) {
    $topic_titles[(int) $topic['id']] = app_api_kb_text_or_slug($topic['title'] ?? '', $topic['slug'] ?? '', 'Тема');
  }
  $primary_articles_by_topic = [];
  foreach ($articles as $article) {
    $topic_id = (int) ($article['topic_id'] ?? 0);
    if ($topic_id > 0 && !isset($primary_articles_by_topic[$topic_id])) {
      $primary_articles_by_topic[$topic_id] = $article;
    }
  }

  $article_ids = array_map(fn($article) => (int) $article['id'], $articles);
  $blocks_by_article = [];
  $files_by_block = [];
  if (!empty($article_ids)) {
    $blocks = [];
    foreach (array_unique([app_api_table('app_kb_article_blocks'), app_api_table('kb_article_blocks')]) as $blocks_table) {
      if (!app_api_table_exists($blocks_table) || !app_api_table_has_column($blocks_table, 'article_id')) {
        continue;
      }
      $placeholders = implode(',', array_fill(0, count($article_ids), '%d'));
      $order_parts = ['article_id ASC'];
      if (app_api_table_has_column($blocks_table, 'sort_order')) $order_parts[] = 'sort_order ASC';
      if (app_api_table_has_column($blocks_table, 'id')) $order_parts[] = 'id ASC';
      $blocks = array_merge($blocks, $wpdb->get_results($wpdb->prepare(
        "SELECT * FROM $blocks_table WHERE article_id IN ($placeholders) ORDER BY " . implode(', ', $order_parts),
        $article_ids
      ), ARRAY_A));
    }
    foreach ($blocks as $block) {
      $blocks_by_article[(int) $block['article_id']][] = $block;
    }

    $block_ids = array_map(fn($block) => (int) $block['id'], $blocks);
    if (!empty($block_ids)) {
      foreach (array_unique([app_api_table('app_kb_block_files'), app_api_table('kb_block_files')]) as $files_table) {
        if (!app_api_table_exists($files_table) || !app_api_table_has_column($files_table, 'block_id')) {
          continue;
        }
        $file_placeholders = implode(',', array_fill(0, count($block_ids), '%d'));
        $order_parts = ['block_id ASC'];
        if (app_api_table_has_column($files_table, 'sort_order')) $order_parts[] = 'sort_order ASC';
        if (app_api_table_has_column($files_table, 'id')) $order_parts[] = 'id ASC';
        $files = $wpdb->get_results($wpdb->prepare(
          "SELECT * FROM $files_table WHERE block_id IN ($file_placeholders) ORDER BY " . implode(', ', $order_parts),
          $block_ids
        ), ARRAY_A);
        foreach ($files as $file) {
          $files_by_block[(int) $file['block_id']][] = $file;
        }
      }
    }
  }

  $items = [];
  foreach ($topics as $topic) {
    $topic_id = (int) $topic['id'];
    $topic_article = $primary_articles_by_topic[$topic_id] ?? null;
    $topic_article_payload = $topic_article
      ? app_api_kb_article_content_payload($topic_article, $blocks_by_article, $files_by_block)
      : ['text' => '', 'blocks' => [], 'media' => []];
    $topic_article_text = $topic_article_payload['text'];
    $items[] = [
      'ID_KB' => $topic_id,
      'Title' => $topic_titles[$topic_id],
      'Text' => $topic_article_text !== '' ? $topic_article_text : app_api_kb_text_or_slug($topic['description'] ?? '', $topic['slug'] ?? '', ''),
      'CreatedAt' => $topic_article['created_at'] ?? ($topic['created_at'] ?? null),
      'Status' => isset($topic['status']) ? (int) $topic['status'] : 1,
      'ParentID' => isset($topic['parent_id']) ? (int) $topic['parent_id'] : null,
      'Blocks' => $topic_article_payload['blocks'],
      'Media' => $topic_article_payload['media'],
    ];
  }

  foreach ($articles as $article) {
    $article_id = (int) $article['id'];
    $topic_id = (int) $article['topic_id'];
    if (isset($topic_titles[$topic_id])) {
      continue;
    }
    $article_title = app_api_kb_text_or_slug($article['title'] ?? '', $article['slug'] ?? '', $topic_titles[$topic_id] ?? 'Материал');
    $compact_article_title = preg_replace('/\s+/u', '', $article_title);
    if (strlen($compact_article_title) < 16 && isset($topic_titles[$topic_id])) {
      $article_title = $topic_titles[$topic_id];
    }
    $article_payload = app_api_kb_article_content_payload($article, $blocks_by_article, $files_by_block);
    $items[] = [
      'ID_KB' => 1000000000 + $article_id,
      'Title' => $article_title,
      'Text' => $article_payload['text'],
      'CreatedAt' => $article['created_at'] ?? null,
      'Status' => isset($article['status']) ? (int) $article['status'] : 1,
      'ParentID' => $topic_id,
      'Blocks' => $article_payload['blocks'],
      'Media' => $article_payload['media'],
    ];
  }

  $total = count($items);
  return [
    'page' => $page,
    'per_page' => $per,
    'total' => $total,
    'items' => array_slice($items, $offset, $per),
  ];
}

function app_api_kb_list(WP_REST_Request $r) {
  global $wpdb;
  [$page, $per, $offset] = app_api_pagination($r);

  $status = $r->get_param('status');
  $status = ($status === null) ? null : app_api_int($status);

  $modern = app_api_kb_modern_items($page, $per, $offset, $status);
  if ($modern !== null) {
    return app_api_ok($modern);
  }

  $t = app_api_kb_topics_source();
  if (!app_api_table_exists($t)) {
    return app_api_ok([
      'page' => $page,
      'per_page' => $per,
      'total' => 0,
      'items' => [],
    ]);
  }

  $schema = app_api_kb_schema($t);
  $id_col = $schema['id'];
  $title_col = $schema['title'];
  if (!$id_col || !$title_col) {
    return app_api_err('KB_TOPICS_SCHEMA_UNSUPPORTED', 500, ['table' => $t]);
  }
  $order_col = $schema['created'] ?: $id_col;
  $status_col = $schema['status'];
  $where = '';
  $args = [];
  if ($status !== null && $status_col) {
    $where = " WHERE `$status_col`=%d";
    $args[] = $status;
  }

  $select = implode(', ', [
    app_api_kb_select_expr($id_col, 'ID_KB', '0'),
    app_api_kb_select_expr($title_col, 'Title'),
    app_api_kb_select_expr($schema['text'], 'Text'),
    app_api_kb_select_expr($schema['created'], 'CreatedAt', 'NULL'),
    app_api_kb_select_expr($status_col, 'Status', '1'),
    app_api_kb_select_expr($schema['parent'], 'ParentID', 'NULL'),
  ]);
  $sql = "SELECT $select FROM $t$where ORDER BY `$order_col` DESC LIMIT %d OFFSET %d";
  $items = $wpdb->get_results($wpdb->prepare($sql, array_merge($args, [$per, $offset])), ARRAY_A);
  $count_sql = "SELECT COUNT(*) FROM $t$where";
  $total = (int) ($args ? $wpdb->get_var($wpdb->prepare($count_sql, $args)) : $wpdb->get_var($count_sql));

  return app_api_ok([
    'page' => $page,
    'per_page' => $per,
    'total' => $total,
    'items' => app_api_kb_normalize_rows($items),
  ]);
}

function app_api_kb_get(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];

  $t = app_api_kb_topics_source();
  $schema = app_api_kb_schema($t);
  $id_col = $schema['id'];
  if (!$id_col) return app_api_err('KB_TOPICS_SCHEMA_UNSUPPORTED', 500, ['table' => $t]);
  $select = implode(', ', [
    app_api_kb_select_expr($id_col, 'ID_KB', '0'),
    app_api_kb_select_expr($schema['title'], 'Title'),
    app_api_kb_select_expr($schema['text'], 'Text'),
    app_api_kb_select_expr($schema['created'], 'CreatedAt', 'NULL'),
    app_api_kb_select_expr($schema['status'], 'Status', '1'),
    app_api_kb_select_expr($schema['parent'], 'ParentID', 'NULL'),
  ]);
  $row = $wpdb->get_row($wpdb->prepare(
    "SELECT $select FROM $t WHERE `$id_col`=%d LIMIT 1",
    $id
  ), ARRAY_A);

  if (!$row) return app_api_err('KB_NOT_FOUND', 404);

  $row = app_api_kb_normalize_rows([$row])[0];

  $tp = app_api_table('app_kb_photos');
  $photos = [];
  if (app_api_table_exists($tp)) {
    $photos = $wpdb->get_results($wpdb->prepare(
      "SELECT Id_photo, Photo FROM $tp WHERE ID_KB_FK=%d ORDER BY Id_photo ASC",
      $id
    ), ARRAY_A);
  }

  $row['photos'] = $photos;
  return app_api_ok($row);
}

function app_api_kb_create(WP_REST_Request $r) {
  global $wpdb;
  $t = app_api_table('app_kb');

  $title = app_api_str($r->get_param('title'), 255);
  $text  = app_api_str($r->get_param('text'), 200000);
  $status = app_api_int($r->get_param('status'), 1);

  if ($title === '' || $text === '') return app_api_err('TITLE_AND_TEXT_REQUIRED', 422);

  $ok = $wpdb->insert($t, [
    'Title' => $title,
    'Text' => $text,
    'CreatedAt' => current_time('mysql'),
    'Status' => $status,
  ], ['%s','%s','%s','%d']);

  if (!$ok) return app_api_err('DB_INSERT_FAILED', 500);
  return app_api_ok(['id' => (int)$wpdb->insert_id], 201);
}

function app_api_kb_update(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];
  $t = app_api_table('app_kb');

  $exists = (int)$wpdb->get_var($wpdb->prepare("SELECT COUNT(*) FROM $t WHERE ID_KB=%d", $id));
  if (!$exists) return app_api_err('KB_NOT_FOUND', 404);

  $data = [];
  $fmt  = [];


  if ($r->get_param('title') !== null) { $data['Title'] = app_api_str($r->get_param('title'), 255); $fmt[] = '%s'; }
  if ($r->get_param('text') !== null)  { $data['Text']  = app_api_str($r->get_param('text'), 200000); $fmt[] = '%s'; }
  if ($r->get_param('status') !== null){ $data['Status']= app_api_int($r->get_param('status'), 1); $fmt[] = '%d'; }

  if (!$data) return app_api_err('NO_FIELDS', 422);

  $ok = $wpdb->update($t, $data, ['ID_KB' => $id], $fmt, ['%d']);
  if ($ok === false) return app_api_err('DB_UPDATE_FAILED', 500);

  return app_api_ok(['updated' => true]);
}

function app_api_kb_delete(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];
  $t = app_api_table('app_kb');

  $ok = $wpdb->delete($t, ['ID_KB' => $id], ['%d']);
  if (!$ok) return app_api_err('KB_NOT_FOUND_OR_NOT_DELETED', 404);

  return app_api_ok(['deleted' => true]);
}

function app_api_kb_photos_list(WP_REST_Request $r) {
  global $wpdb;
  $id = (int)$r['id'];

  $tp = app_api_table('app_kb_photos');
  $photos = $wpdb->get_results($wpdb->prepare(
    "SELECT Id_photo, Photo FROM $tp WHERE ID_KB_FK=%d ORDER BY Id_photo ASC",
    $id
  ), ARRAY_A);

  return app_api_ok(['kb_id' => $id, 'photos' => $photos]);
}

function app_api_kb_photo_add(WP_REST_Request $r) {
  global $wpdb;
  $kb_id = (int)$r['id'];
  $photo = app_api_str($r->get_param('photo'), 500);
  if ($photo === '') return app_api_err('PHOTO_REQUIRED', 422);

  $tkb = app_api_table('app_kb');
  $exists = (int)$wpdb->get_var($wpdb->prepare("SELECT COUNT(*) FROM $tkb WHERE ID_KB=%d", $kb_id));
  if (!$exists) return app_api_err('KB_NOT_FOUND', 404);

  $tp = app_api_table('app_kb_photos');
  $ok = $wpdb->insert($tp, [
    'Photo' => $photo,
    'ID_KB_FK' => $kb_id,
  ], ['%s','%d']);

  if (!$ok) return app_api_err('DB_INSERT_FAILED', 500);
  return app_api_ok(['photo_id' => (int)$wpdb->insert_id], 201);
}

function app_api_kb_photo_delete(WP_REST_Request $r) {
  global $wpdb;
  $photo_id = (int)$r['photo_id'];
  $tp = app_api_table('app_kb_photos');

  $ok = $wpdb->delete($tp, ['Id_photo' => $photo_id], ['%d']);
  if (!$ok) return app_api_err('PHOTO_NOT_FOUND', 404);

  return app_api_ok(['deleted' => true]);
}
