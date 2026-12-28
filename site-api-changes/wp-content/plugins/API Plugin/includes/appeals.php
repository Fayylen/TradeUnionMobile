<?php
function app_api_appeal_types() {
  return [
    ['key' => 'question', 'label' => 'Вопрос'],
    ['key' => 'suggestion', 'label' => 'Предложение'],
    ['key' => 'complaint', 'label' => 'Жалоба'],
  ];
}

function app_api_appeal_type_label($type) {
  foreach (app_api_appeal_types() as $item) {
    if ($item['key'] === $type) {
      return $item['label'];
    }
  }

  return $type;
}

function app_api_format_appeal_item($post) {
  $post_id = (int) $post->ID;

  return [
    'id' => $post_id,
    'subject' => get_the_title($post_id),
    'type' => (string) get_post_meta($post_id, '_appeal_type', true),
    'type_label' => app_api_appeal_type_label((string) get_post_meta($post_id, '_appeal_type', true)),
    'message' => wp_strip_all_tags((string) get_post_field('post_content', $post_id)),
    'status' => (string) get_post_meta($post_id, '_appeal_status', true),
    'response' => (string) get_post_meta($post_id, '_appeal_response', true),
    'response_date' => (string) get_post_meta($post_id, '_appeal_response_date', true),
    'expected_response_date' => (string) get_post_meta($post_id, '_appeal_expected_response_date', true),
    'is_anonymous' => (bool) ((int) get_post_meta($post_id, '_appeal_is_anonymous', true)),
    'created_at' => get_the_date('Y-m-d H:i:s', $post_id),
  ];
}

function app_api_appeal_types_list() {
  return app_api_ok(['items' => app_api_appeal_types()]);
}

function app_api_appeals_list(WP_REST_Request $r) {
  [$page, $per] = app_api_pagination($r);
  $user_id = get_current_user_id();
  $is_admin = current_user_can('manage_options');

  $args = [
    'post_type' => 'employee_appeal',
    'post_status' => 'publish',
    'posts_per_page' => $per,
    'paged' => $page,
    'orderby' => 'date',
    'order' => 'DESC',
  ];

  if (!$is_admin) {
    $args['meta_query'] = [
      [
        'key' => '_appeal_user_id',
        'value' => $user_id,
        'compare' => '=',
        'type' => 'NUMERIC',
      ],
    ];
  }

  $query = new WP_Query($args);
  $items = array_map('app_api_format_appeal_item', $query->posts);

  wp_reset_postdata();

  return app_api_ok([
    'page' => $page,
    'per_page' => $per,
    'total' => (int) $query->found_posts,
    'items' => $items,
  ]);
}

function app_api_appeals_get(WP_REST_Request $r) {
  $appeal_id = (int) $r['id'];
  $post = get_post($appeal_id);

  if (!$post || $post->post_type !== 'employee_appeal') {
    return app_api_err('APPEAL_NOT_FOUND', 404);
  }

  $user_id = get_current_user_id();
  $is_admin = current_user_can('manage_options');
  $owner_id = (int) get_post_meta($appeal_id, '_appeal_user_id', true);

  if (!$is_admin && $owner_id !== $user_id) {
    return app_api_err('FORBIDDEN', 403);
  }

  return app_api_ok(app_api_format_appeal_item($post));
}

function app_api_appeals_create(WP_REST_Request $r) {
  $user_id = get_current_user_id();
  $subject = sanitize_text_field((string) $r->get_param('subject'));
  $type = sanitize_key((string) $r->get_param('type'));
  $message = sanitize_textarea_field((string) $r->get_param('message'));
  $is_anonymous = rest_sanitize_boolean($r->get_param('is_anonymous')) ? 1 : 0;

  $allowed_types = array_column(app_api_appeal_types(), 'key');
  if ($subject === '' || $message === '' || !in_array($type, $allowed_types, true)) {
    return app_api_err('SUBJECT_TYPE_MESSAGE_REQUIRED', 422);
  }

  $post_id = wp_insert_post([
    'post_type' => 'employee_appeal',
    'post_status' => 'publish',
    'post_title' => $subject,
    'post_content' => $message,
    'post_author' => $user_id,
  ], true);

  if (is_wp_error($post_id) || !$post_id) {
    return app_api_err('APPEAL_CREATE_FAILED', 500);
  }

  update_post_meta($post_id, '_appeal_user_id', $user_id);
  update_post_meta($post_id, '_appeal_type', $type);
  update_post_meta($post_id, '_appeal_is_anonymous', $is_anonymous);
  update_post_meta($post_id, '_appeal_response', '');
  update_post_meta($post_id, '_appeal_response_date', '');
  update_post_meta($post_id, '_appeal_status', 'new');
  update_post_meta(
    $post_id,
    '_appeal_expected_response_date',
    date('Y-m-d', current_time('timestamp') + 10 * DAY_IN_SECONDS)
  );

  do_action('child_appeal_created', $post_id);

  return app_api_ok(app_api_format_appeal_item(get_post($post_id)), 201);
}
