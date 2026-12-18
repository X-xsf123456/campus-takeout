# -*- coding: utf-8 -*-
"""生成校园智慧外卖演示订单数据（订单、明细、跟踪、评价、用券记录）输出 sql/03_orders.sql"""
import random
from datetime import datetime, timedelta

random.seed(20251114)
NOW = datetime.now().replace(microsecond=0)

# id, name, price, merchant_id, image
DISHES = [
    (101, '麻辣香锅（微辣）', 18.00, 1, '/images/dishes/101.png'),
    (102, '麻辣香锅（中辣）', 18.50, 1, '/images/dishes/102.png'),
    (103, '干锅花菜', 12.00, 1, '/images/dishes/103.png'),
    (104, '香辣鸡翅', 14.00, 1, '/images/dishes/104.png'),
    (105, '米饭', 2.00, 1, '/images/dishes/105.png'),
    (106, '酸梅汤', 4.00, 1, '/images/dishes/106.png'),
    (201, '黄焖鸡米饭（小份）', 16.00, 2, '/images/dishes/201.png'),
    (202, '黄焖鸡米饭（大份）', 20.00, 2, '/images/dishes/202.png'),
    (203, '黄焖排骨米饭', 22.00, 2, '/images/dishes/203.png'),
    (204, '黄焖豆腐米饭', 15.00, 2, '/images/dishes/204.png'),
    (205, '可乐', 3.50, 2, '/images/dishes/205.png'),
    (206, '卤蛋', 2.00, 2, '/images/dishes/206.png'),
    (301, '兰州牛肉面（小碗）', 13.00, 3, '/images/dishes/301.png'),
    (302, '兰州牛肉面（大碗）', 16.00, 3, '/images/dishes/302.png'),
    (303, '牛肉拉面加肉', 22.00, 3, '/images/dishes/303.png'),
    (304, '凉拌牛肉', 18.00, 3, '/images/dishes/304.png'),
    (305, '兰州小菜', 3.00, 3, '/images/dishes/305.png'),
    (306, '牛肉包子（2个）', 6.00, 3, '/images/dishes/306.png'),
    (401, '鸡胸肉沙拉', 22.00, 4, '/images/dishes/401.png'),
    (402, '牛油果沙拉', 26.00, 4, '/images/dishes/402.png'),
    (403, '全麦三明治', 15.00, 4, '/images/dishes/403.png'),
    (404, '低脂酸奶杯', 9.00, 4, '/images/dishes/404.png'),
    (405, '藜麦饭', 18.00, 4, '/images/dishes/405.png'),
    (501, '生椰拿铁', 15.00, 5, '/images/dishes/501.png'),
    (502, '美式咖啡', 12.00, 5, '/images/dishes/502.png'),
    (503, '珍珠奶茶', 12.00, 5, '/images/dishes/503.png'),
    (504, '杨枝甘露', 16.00, 5, '/images/dishes/504.png'),
    (505, '柠檬茶', 10.00, 5, '/images/dishes/505.png'),
    (506, '提拉米苏', 18.00, 5, '/images/dishes/506.png'),
    (601, '新疆炒米粉（中辣）', 17.00, 6, '/images/dishes/601.png'),
    (602, '新疆炒米粉（爆辣）', 18.00, 6, '/images/dishes/602.png'),
    (603, '烤包子（2个）', 6.00, 6, '/images/dishes/603.png'),
    (604, '羊肉串（3串）', 15.00, 6, '/images/dishes/604.png'),
    (605, '馕', 5.00, 6, '/images/dishes/605.png'),
    (606, '手工酸奶', 10.00, 6, '/images/dishes/606.png'),
]
MERCHANT_FEE = {1: 2.00, 2: 2.00, 3: 2.00, 4: 3.00, 5: 2.00, 6: 2.00}
USERS = {
    1: ('张同学', '13811110001', 1, '东区 7 号宿舍楼 302'),
    2: ('李同学', '13811110002', 3, '西区 3 号宿舍楼 501'),
    3: ('王同学', '13811110003', 4, '北区 12 号宿舍楼 106'),
    4: ('赵同学', '13811110004', 5, '东区 9 号宿舍楼 208'),
    5: ('陈同学', '13811110005', 6, '实验楼 B 座 407'),
    6: ('刘同学', '13811110006', 7, '西区 5 号宿舍楼 311'),
    7: ('周同学', '13811110007', 8, '北区 2 号宿舍楼 502'),
    8: ('吴同学', '13811110008', 9, '东区 1 号宿舍楼 101'),
}
COUPONS = {1: (1, 5.00, 0.00), 2: (1, 3.00, 20.00), 3: (1, 8.00, 50.00),
           4: (2, 0.90, 30.00), 5: (1, 6.00, 25.00), 6: (1, 5.00, 30.00)}
REVIEWS = [
    '味道很不错，份量也足，配送很快，下次还会再来！',
    '食堂出品就是放心，热乎的，好评。',
    '包装很干净，骑手小哥态度很好，点赞。',
    '味道可以，就是稍微有点咸，整体满意。',
    '出餐速度很快，午休时间完全来得及。',
    '价格实惠，分量对学生党很友好。',
    '备注了不要辣，商家有认真看，感谢。',
    '第一次点，超出预期，推荐给室友了。',
    '配送稍微慢了一点，但味道值得等待。',
    '环境干净卫生，吃着放心，五星好评。',
]
REPLIES = ['感谢同学的支持，欢迎常来！', '谢谢认可，我们会继续保持～', '抱歉让您久等了，已优化出餐流程，欢迎再次光临。', '']

orders = []      # tuple
details = []     # (order_id, name, image, dish_id, number, amount)
tracks = []      # (order_id, status, content, operator_type, operator_id, create_time)
reviews = []     # (order_id, user_id, merchant_id, rating, content, images, reply, reply_time, create_time)
ucs = []         # (user_id, coupon_id, status, order_id, receive_time, use_time)

numbers = set()
oid = 0
review_seq = 0
uc_seq = 0


def dt(v):
    return v.strftime('%Y-%m-%d %H:%M:%S')


def rand_time(day, today=False):
    hours = [11, 11, 12, 12, 13, 17, 17, 18, 18] if today else [11, 11, 12, 12, 13, 17, 17, 18, 18, 19, 20]
    return day.replace(hour=random.choice(hours), minute=random.randint(0, 59), second=random.randint(0, 59))


def new_number(t):
    while True:
        n = 'CO' + t.strftime('%Y%m%d') + str(random.randint(100000, 999999))
        if n not in numbers:
            numbers.add(n)
            return n


def build(day, uid, merchant_id, status, today=False):
    global oid, review_seq, uc_seq
    oid += 1
    dishes = [d for d in DISHES if d[3] == merchant_id]
    picks = random.sample(dishes, random.randint(1, min(3, len(dishes))))
    lines = [(d, random.randint(1, 2)) for d in picks]
    total = sum(d[2] * n for d, n in lines)
    fee = MERCHANT_FEE[merchant_id]
    discount, coupon_id = 0.0, None
    if status in (2, 3, 4, 5) and random.random() < 0.28:
        cid = random.choice([1, 2, 3, 4, 5, 6])
        ctype, camount, cmin = COUPONS[cid]
        if cid == 5 and merchant_id != 5:
            cid = 2
            ctype, camount, cmin = COUPONS[2]
        if total >= cmin:
            coupon_id = cid
            discount = camount if ctype == 1 else round(min(total * (1 - camount), 15.0), 2)
    amount = max(round(total + fee - discount, 2), 0.01)
    if amount < 5:
        discount = 0.0
        coupon_id = None
        amount = round(total + fee, 2)
    t = rand_time(day, today)
    if status == 1:
        t = NOW - timedelta(minutes=random.randint(2, 10))
    name, phone, addr_id, addr = USERS[uid]
    pay_status = 0 if status == 1 else (2 if status == 6 and random.random() < 0.3 else 1)
    checkout = None if status == 1 else t + timedelta(minutes=random.randint(1, 3))
    delivery_time = t + timedelta(minutes=random.randint(20, 45)) if status == 5 else None
    cancel_time = t + timedelta(minutes=random.randint(2, 12)) if status == 6 else None
    cancel_reason = random.choice(['用户临时有事，取消订单', '地址填写有误，重新下单', '等待时间过长']) if status == 6 else None
    rider = random.choice([5, 6]) if status in (4, 5) else None
    remark = random.choice(['少放辣，谢谢', '多给一双筷子', '不要香菜', '放宿舍楼下即可', '尽快送达，谢谢', ''])
    number = new_number(t)
    est = t + timedelta(minutes=40)
    orders.append((oid, number, status, uid, merchant_id, addr_id, dt(t),
                   dt(checkout) if checkout else None, random.choice([1, 1, 2]), pay_status,
                   amount, fee, discount, coupon_id, rider, remark, phone, addr, name, name,
                   cancel_reason, None, dt(cancel_time) if cancel_time else None,
                   dt(est), 1, dt(delivery_time) if delivery_time else None, 0, 1, 1))
    for d, n in lines:
        details.append((oid, d[1], d[4], d[0], n, d[2]))
    tracks.append((oid, 1, '订单已提交，等待支付', 'USER', uid, dt(t)))
    if status != 1:
        tracks.append((oid, 2, '支付成功，等待商家接单', 'USER', uid, dt(checkout)))
    if status in (3, 4, 5):
        tracks.append((oid, 3, '商家已接单，正在备餐', 'MERCHANT', 2, dt(checkout + timedelta(minutes=2))))
    if status in (4, 5):
        tracks.append((oid, 4, '骑手已取餐，正在配送中', 'RIDER', rider, dt(checkout + timedelta(minutes=10))))
    if status == 5:
        tracks.append((oid, 5, '订单已送达，感谢使用校园外卖', 'RIDER', rider, dt(delivery_time)))
    if status == 6:
        tracks.append((oid, 6, '订单已取消：' + cancel_reason, 'USER', uid, dt(cancel_time)))
    if coupon_id and status != 6:
        uc_seq += 1
        ucs.append((uid, coupon_id, 1, oid, dt(t - timedelta(days=random.randint(1, 5))), dt(checkout)))
    if status == 5 and random.random() < 0.55:
        review_seq += 1
        reply = random.choice(REPLIES)
        reviews.append((oid, uid, merchant_id, random.choices([5, 5, 4, 4, 3], k=1)[0],
                        random.choice(REVIEWS),
                        random.choice([None, None, '/images/dishes/105.png']),
                        reply, dt(delivery_time + timedelta(hours=2)) if reply else None,
                        dt(delivery_time + timedelta(minutes=30))))


# 历史 45 天
for back in range(45, 0, -1):
    day = (NOW - timedelta(days=back)).replace(hour=0, minute=0, second=0, microsecond=0)
    for _ in range(random.randint(5, 11)):
        uid = random.randint(1, 8)
        mid = random.choices([1, 2, 3, 4, 5, 6], weights=[26, 24, 22, 8, 14, 6])[0]
        if back <= 3:
            r = random.random()
            status = 5 if r < 0.45 else 4 if r < 0.55 else 3 if r < 0.65 else 2 if r < 0.88 else 1 if r < 0.95 else 6
        else:
            status = 6 if random.random() < 0.07 else 5
        build(day, uid, mid, status)

# 今天
today = NOW.replace(hour=0, minute=0, second=0, microsecond=0)
for i, status in enumerate([2, 2, 2, 3, 3, 4, 5, 5, 6, 1]):
    build(today, (i % 8) + 1, random.choice([1, 2, 3, 5]), status, today=True)


def s(v):
    return 'NULL' if v is None else "'" + str(v).replace("'", "''") + "'"


def n(v):
    return 'NULL' if v is None else str(v)


out = ['-- 校园智慧外卖演示订单数据（generate_orders.py 生成）', 'USE `campus_takeout`;',
       'SET NAMES utf8mb4;', '',
       'INSERT INTO `orders` (`id`,`number`,`status`,`user_id`,`merchant_id`,`address_book_id`,`order_time`,`checkout_time`,`pay_method`,`pay_status`,`amount`,`delivery_fee`,`discount_amount`,`coupon_id`,`rider_id`,`remark`,`phone`,`address`,`user_name`,`consignee`,`cancel_reason`,`rejection_reason`,`cancel_time`,`estimated_delivery_time`,`delivery_status`,`delivery_time`,`pack_amount`,`tableware_number`,`tableware_status`) VALUES']
rows = []
for r in orders:
    rows.append('(' + ','.join([n(r[0]), s(r[1]), n(r[2]), n(r[3]), n(r[4]), n(r[5]), s(r[6]), s(r[7]),
                                n(r[8]), n(r[9]), f'{r[10]:.2f}', f'{r[11]:.2f}', f'{r[12]:.2f}',
                                n(r[13]), n(r[14]), s(r[15]), s(r[16]), s(r[17]), s(r[18]), s(r[19]),
                                s(r[20]), s(r[21]), s(r[22]), s(r[23]), n(r[24]), s(r[25]),
                                n(r[26]), n(r[27]), n(r[28])]) + ')')
out.append(',\n'.join(rows) + ';')
out += ['', 'INSERT INTO `order_detail` (`order_id`,`name`,`image`,`dish_id`,`number`,`amount`) VALUES']
out.append(',\n'.join(f"({d[0]},{s(d[1])},{s(d[2])},{d[3]},{d[4]},{d[5]:.2f})" for d in details) + ';')
out += ['', 'INSERT INTO `order_tracking` (`order_id`,`status`,`content`,`operator_type`,`operator_id`,`create_time`) VALUES']
out.append(',\n'.join(f"({t[0]},{t[1]},{s(t[2])},'{t[3]}',{n(t[4])},{s(t[5])})" for t in tracks) + ';')
out += ['', 'INSERT INTO `review` (`order_id`,`user_id`,`merchant_id`,`rating`,`content`,`images`,`reply`,`reply_time`,`create_time`) VALUES']
out.append(',\n'.join(f"({r[0]},{r[1]},{r[2]},{r[3]},{s(r[4])},{s(r[5])},{s(r[6])},{s(r[7])},{s(r[8])})" for r in reviews) + ';')
out += ['', 'INSERT INTO `user_coupon` (`user_id`,`coupon_id`,`status`,`order_id`,`receive_time`,`use_time`) VALUES']
out.append(',\n'.join(f"({u[0]},{u[1]},{u[2]},{u[3]},{s(u[4])},{s(u[5])})" for u in ucs) + ';')

with open('03_orders.sql', 'w', encoding='utf-8') as f:
    f.write('\n'.join(out))
print('orders', len(orders), 'details', len(details), 'tracks', len(tracks), 'reviews', len(reviews), 'ucs', len(ucs))
