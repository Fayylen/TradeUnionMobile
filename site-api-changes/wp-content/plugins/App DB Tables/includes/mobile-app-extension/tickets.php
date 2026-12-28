<?php
function appdb_mobile_ext_issue_ticket($event_id, $wp_user_id, $booking_id = null, $ticket_label = null) {
    global $wpdb;
    $p = $wpdb->prefix;

    $ticket_code = hash_hmac('sha256', wp_generate_uuid4(), wp_salt('auth'));
    $ticket_code = substr($ticket_code, 0, 32);
    $qr_payload = 'TICKET:' . $ticket_code;

    $data = [
        'ID_event_FK' => (int) $event_id,
        'wp_user_id'  => (int) $wp_user_id,
        'ticket_code' => $ticket_code,
        'qr_payload'  => $qr_payload,
        'TicketLabel' => $ticket_label,
        'Status'      => 1,
        'IsUsed'      => 0,
    ];

    $formats = ['%d', '%d', '%s', '%s', '%s', '%d', '%d'];

    if ($booking_id !== null) {
        $data['ID_booking_FK'] = (int) $booking_id;
        $data = [
            'ID_event_FK'   => (int) $event_id,
            'ID_booking_FK' => (int) $booking_id,
            'wp_user_id'    => (int) $wp_user_id,
            'ticket_code'   => $ticket_code,
            'qr_payload'    => $qr_payload,
            'TicketLabel'   => $ticket_label,
            'Status'        => 1,
            'IsUsed'        => 0,
        ];
        $formats = ['%d', '%d', '%d', '%s', '%s', '%s', '%d', '%d'];
    }

    $wpdb->insert("{$p}app_event_tickets", $data, $formats);

    return [
        'ticket_id'   => (int) $wpdb->insert_id,
        'ticket_code' => $ticket_code,
        'qr_payload'  => $qr_payload,
    ];
}

function appdb_mobile_ext_validate_ticket($ticket_code, $mark_used = false) {
    global $wpdb;
    $p = $wpdb->prefix;

    $ticket_code = sanitize_text_field($ticket_code);

    $row = $wpdb->get_row(
        $wpdb->prepare(
            "SELECT * FROM {$p}app_event_tickets WHERE ticket_code = %s LIMIT 1",
            $ticket_code
        ),
        ARRAY_A
    );

    if (!$row) {
        return ['valid' => false, 'reason' => 'NOT_FOUND'];
    }

    if ((int) $row['Status'] !== 1) {
        return ['valid' => false, 'reason' => 'INACTIVE'];
    }

    if ((int) $row['IsUsed'] === 1) {
        return ['valid' => false, 'reason' => 'ALREADY_USED'];
    }

    if ($mark_used) {
        $wpdb->update(
            "{$p}app_event_tickets",
            [
                'IsUsed' => 1,
                'UsedAt' => current_time('mysql'),
            ],
            [
                'ID_ticket' => (int) $row['ID_ticket'],
            ],
            ['%d', '%s'],
            ['%d']
        );
    }

    return [
        'valid'      => true,
        'ticket_id'  => (int) $row['ID_ticket'],
        'event_id'   => (int) $row['ID_event_FK'],
        'booking_id' => isset($row['ID_booking_FK']) ? (int) $row['ID_booking_FK'] : 0,
        'user_id'    => (int) $row['wp_user_id'],
    ];
}

