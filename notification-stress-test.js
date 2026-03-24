import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomString } from 'https://jslib.k6.io/k6-utils/1.1.0/index.js';

// ─── CONFIG ───────────────────────────────────────────────
const AUTH_URL         = 'http://localhost:8081';
const NOTIFICATION_URL = 'http://localhost:8084';

export let options = {
    stages: [
        { duration: '30s', target: 10 },
        { duration: '1m',  target: 50 },
        { duration: '30s', target: 0  },
    ],
    thresholds: {
        http_req_duration:                          ['p(95)<2000'],
        'http_req_duration{op:createNotification}': ['p(95)<500'],
        'http_req_duration{op:deleteNotification}': ['p(95)<500'],
        'http_req_duration{op:getMyNotifications}': ['p(95)<500'],
        'http_req_duration{op:getUnread}':          ['p(95)<500'],
        'http_req_duration{op:getUnreadCount}':     ['p(95)<300'],
        'http_req_duration{op:markAsRead}':         ['p(95)<500'],
        'http_req_duration{op:markAllAsRead}':      ['p(95)<500'],
        http_req_failed:                            ['rate<0.05'],
    },
};

// ─── UTILS ────────────────────────────────────────────────
function safeJson(res) {
    try {
        return res.json();
    } catch (e) {
        return null;
    }
}

// ─── SETUP ────────────────────────────────────────────────
export function setup() {
    const email = `setup_${randomString(8)}@example.com`;
    const password = 'password123';

    http.post(`${AUTH_URL}/api/auth/register`,
        JSON.stringify({
            username: `setup_${randomString(6)}`,
            email,
            password,
            role: 'USER'
        }),
        { headers: { 'Content-Type': 'application/json' } }
    );

    const loginRes = http.post(`${AUTH_URL}/api/auth/login`,
        JSON.stringify({ email, password }),
        { headers: { 'Content-Type': 'application/json' } }
    );

    let token = null;
    if (loginRes.status === 200 && loginRes.body) {
        const json = safeJson(loginRes);
        token = json?.token;
    }

    return { token };
}

// ─── MAIN ─────────────────────────────────────────────────
export default function (data) {

    const randomUser = randomString(6);
    const email = `notif_${randomUser}@example.com`;
    const password = 'password123';

    // ── register ──
    http.post(`${AUTH_URL}/api/auth/register`,
        JSON.stringify({
            username: `notif_${randomUser}`,
            email,
            password,
            role: 'USER'
        }),
        { headers: { 'Content-Type': 'application/json' } }
    );

    // ── login ──
    const loginRes = http.post(`${AUTH_URL}/api/auth/login`,
        JSON.stringify({ email, password }),
        { headers: { 'Content-Type': 'application/json' } }
    );

    let token = null;
    if (loginRes.status === 200 && loginRes.body) {
        const json = safeJson(loginRes);
        token = json?.token;
    }

    check(loginRes, { 'login ok': (r) => r.status === 200 });

    const headers = token
        ? { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' }
        : {};

    sleep(0.3);

    // ── 0. CREATE NOTIFICATION ─────────────────────────────
    const createRes = http.post(`${NOTIFICATION_URL}/api/notifications/test`, null, {
        headers,
        tags: { op: 'createNotification' }
    });
    check(createRes, { 'create notification 201': (r) => r.status === 201 });

    let notifications = [];
    if (createRes.status === 201 && createRes.body) {
        notifications.push(safeJson(createRes));
    }

    sleep(0.3);

    // ── 1. GET MY ──────────────────────────────────────────
    const myRes = http.get(`${NOTIFICATION_URL}/api/notifications/my`, {
        headers,
        tags: { op: 'getMyNotifications' }
    });
    check(myRes, { 'my notifications 200': (r) => r.status === 200 });

    if (myRes.status === 200 && myRes.body) {
        notifications = safeJson(myRes) || notifications;
    }

    sleep(0.3);

    // ── 2. UNREAD ──────────────────────────────────────────
    const unreadRes = http.get(`${NOTIFICATION_URL}/api/notifications/my/unread`, {
        headers,
        tags: { op: 'getUnread' }
    });
    check(unreadRes, { 'unread 200': (r) => r.status === 200 });

    sleep(0.3);

    // ── 3. COUNT ───────────────────────────────────────────
    const countRes = http.get(`${NOTIFICATION_URL}/api/notifications/my/unread/count`, {
        headers,
        tags: { op: 'getUnreadCount' }
    });
    check(countRes, { 'count 200': (r) => r.status === 200 });

    sleep(0.3);

    // ── 4. MARK ALL ────────────────────────────────────────
    const markAllRes = http.patch(`${NOTIFICATION_URL}/api/notifications/my/read-all`, null, {
        headers,
        tags: { op: 'markAllAsRead' }
    });
    check(markAllRes, { 'mark all 204': (r) => r.status === 204 });

    sleep(0.3);

    // ── 5. IF EXISTS → MARK AS READ + DELETE ───────────────
    if (notifications.length > 0) {
        const id = notifications[0].id;

        // get by id
        const getByIdRes = http.get(`${NOTIFICATION_URL}/api/notifications/${id}`, {
            headers,
            tags: { op: 'getById' }
        });

        if (getByIdRes.status === 200) {
            // mark as read
            const markReadRes = http.patch(`${NOTIFICATION_URL}/api/notifications/${id}/read`, null, {
                headers,
                tags: { op: 'markAsRead' }
            });
            check(markReadRes, { 'mark read 200': (r) => r.status === 200 });

            // delete
            const deleteRes = http.del(`${NOTIFICATION_URL}/api/notifications/${id}`, null, {
                headers,
                tags: { op: 'deleteNotification' }
            });
            check(deleteRes, { 'delete 204': (r) => r.status === 204 || r.status === 404 });

            if (deleteRes.status !== 204) {
                console.warn('DELETE notification failed:', deleteRes.status, deleteRes.body);
            }
        }
    }

    sleep(1);
}