CREATE OR REPLACE PACKAGE PKG_EXCHANGE AS

  PROCEDURE SP_PROCESS_ORDER (
    p_action         IN     VARCHAR2,
    p_stock_code     IN     STOCK.stock_code%TYPE,
    p_broker_code    IN     BROKER.broker_code%TYPE,
    p_account_no     IN     ORDERS.account_no%TYPE,
    p_side           IN     ORDERS.side%TYPE,
    p_order_type     IN     ORDERS.order_type%TYPE,
    p_price          IN     ORDERS.price%TYPE,
    p_qty            IN     ORDERS.qty%TYPE,
    p_order_seq      IN OUT ORDERS.order_seq%TYPE,
    p_trade_cnt      OUT    NUMBER,
    p_filled_qty     OUT    NUMBER,
    p_avg_price      OUT    NUMBER,
    p_alert_cnt      OUT    NUMBER,
    p_warning_level  OUT    STOCK.warning_level%TYPE
  );

  PROCEDURE SP_OPEN_MARKET;

END PKG_EXCHANGE;
/

CREATE OR REPLACE PACKAGE BODY PKG_EXCHANGE AS

  C_LIMIT_RATE         CONSTANT NUMBER := 0.3;
  C_SPOOF_MIN_QTY      CONSTANT NUMBER := 1000;
  C_SPOOF_REMAIN_RATE  CONSTANT NUMBER := 0.9;
  C_SPOOF_SECONDS      CONSTANT NUMBER := 5;
  C_CAUTION_RATE       CONSTANT NUMBER := 0.1;
  C_CAUTION_CNT        CONSTANT NUMBER := 3;
  C_WARNING_CNT        CONSTANT NUMBER := 5;
  C_DANGER_CNT         CONSTANT NUMBER := 10;

  PROCEDURE SP_SURVEIL_STOCK (
    p_stock_code     IN  STOCK.stock_code%TYPE,
    p_order_seq      IN  ORDERS.order_seq%TYPE,
    p_alert_cnt      OUT NUMBER,
    p_warning_level  OUT STOCK.warning_level%TYPE
  ) AS
    v_status       ORDERS.status%TYPE;
    v_order_type   ORDERS.order_type%TYPE;
    v_qty          ORDERS.qty%TYPE;
    v_remain_qty   ORDERS.remain_qty%TYPE;
    v_created_at   ORDERS.created_at%TYPE;
    v_canceled_at  ORDERS.canceled_at%TYPE;

    v_base_price   STOCK.base_price%TYPE;
    v_cur_price    STOCK.current_price%TYPE;
    v_upper_limit  STOCK.upper_limit%TYPE;
    v_lower_limit  STOCK.lower_limit%TYPE;
    v_cur_level    STOCK.warning_level%TYPE;
    v_new_level    STOCK.warning_level%TYPE;
    v_cur_rank     NUMBER;
    v_new_rank     NUMBER;
    v_today_cnt    NUMBER;
  BEGIN
    SELECT status, order_type, qty, remain_qty, created_at, canceled_at
      INTO v_status, v_order_type, v_qty, v_remain_qty, v_created_at, v_canceled_at
      FROM ORDERS
     WHERE stock_code = p_stock_code
       AND order_seq  = p_order_seq;

    IF v_status = 'CANCELED'
       AND v_order_type = 'LIMIT'
       AND v_qty >= C_SPOOF_MIN_QTY
       AND v_remain_qty / v_qty >= C_SPOOF_REMAIN_RATE
       AND v_canceled_at - v_created_at <= NUMTODSINTERVAL(C_SPOOF_SECONDS, 'SECOND') THEN
      INSERT INTO SURV_ALERT (alert_id, stock_code, ref_order_seq, ref_trade_id,
                              alert_type, detail, detected_at)
      VALUES (SEQ_ALERT.NEXTVAL, p_stock_code, p_order_seq, NULL,
              'SPOOFING',
              '대량 주문 ' || v_qty || '주 중 ' || v_remain_qty || '주 미체결 상태로 접수 후 '
                || C_SPOOF_SECONDS || '초 안에 취소',
              SYSTIMESTAMP);
    END IF;

    SELECT COUNT(*)
      INTO p_alert_cnt
      FROM SURV_ALERT
     WHERE stock_code    = p_stock_code
       AND ref_order_seq = p_order_seq;

    SELECT base_price, current_price, upper_limit, lower_limit, warning_level
      INTO v_base_price, v_cur_price, v_upper_limit, v_lower_limit, v_cur_level
      FROM STOCK
     WHERE stock_code = p_stock_code;

    SELECT COUNT(*)
      INTO v_today_cnt
      FROM SURV_ALERT
     WHERE stock_code  = p_stock_code
       AND detected_at >= TRUNC(SYSDATE);

    IF v_today_cnt >= C_DANGER_CNT THEN
      v_new_level := 'DANGER';
    ELSIF v_cur_price >= v_upper_limit OR v_cur_price <= v_lower_limit
          OR v_today_cnt >= C_WARNING_CNT THEN
      v_new_level := 'WARNING';
    ELSIF ABS(v_cur_price - v_base_price) / v_base_price >= C_CAUTION_RATE
          OR v_today_cnt >= C_CAUTION_CNT THEN
      v_new_level := 'CAUTION';
    ELSE
      v_new_level := 'NONE';
    END IF;

    v_cur_rank := CASE v_cur_level WHEN 'NONE' THEN 0 WHEN 'CAUTION' THEN 1
                                   WHEN 'WARNING' THEN 2 ELSE 3 END;
    v_new_rank := CASE v_new_level WHEN 'NONE' THEN 0 WHEN 'CAUTION' THEN 1
                                   WHEN 'WARNING' THEN 2 ELSE 3 END;

    IF v_new_rank > v_cur_rank THEN
      IF v_new_level = 'DANGER' THEN
        UPDATE STOCK
           SET warning_level = 'DANGER',
               trade_status  = 'HALTED'
         WHERE stock_code = p_stock_code;
      ELSE
        UPDATE STOCK
           SET warning_level = v_new_level
         WHERE stock_code = p_stock_code;
      END IF;
      p_warning_level := v_new_level;
    ELSE
      p_warning_level := v_cur_level;
    END IF;
  END SP_SURVEIL_STOCK;

  PROCEDURE SP_PROCESS_ORDER (
    p_action         IN     VARCHAR2,
    p_stock_code     IN     STOCK.stock_code%TYPE,
    p_broker_code    IN     BROKER.broker_code%TYPE,
    p_account_no     IN     ORDERS.account_no%TYPE,
    p_side           IN     ORDERS.side%TYPE,
    p_order_type     IN     ORDERS.order_type%TYPE,
    p_price          IN     ORDERS.price%TYPE,
    p_qty            IN     ORDERS.qty%TYPE,
    p_order_seq      IN OUT ORDERS.order_seq%TYPE,
    p_trade_cnt      OUT    NUMBER,
    p_filled_qty     OUT    NUMBER,
    p_avg_price      OUT    NUMBER,
    p_alert_cnt      OUT    NUMBER,
    p_warning_level  OUT    STOCK.warning_level%TYPE
  ) AS
    v_trade_status   STOCK.trade_status%TYPE;
    v_upper_limit    STOCK.upper_limit%TYPE;
    v_lower_limit    STOCK.lower_limit%TYPE;
    v_broker_status  BROKER.status%TYPE;
    v_order_broker   ORDERS.broker_code%TYPE;
    v_order_status   ORDERS.status%TYPE;

    v_remain         NUMBER;
    v_trade_qty      NUMBER;
    v_buy_seq        ORDERS.order_seq%TYPE;
    v_sell_seq       ORDERS.order_seq%TYPE;
    v_trade_cnt      NUMBER := 0;
    v_filled_qty     NUMBER := 0;
    v_amount         NUMBER := 0;

    v_book_seq       ORDERS.order_seq%TYPE;
    v_book_price     ORDERS.price%TYPE;
    v_book_remain    ORDERS.remain_qty%TYPE;

    CURSOR c_book IS
      SELECT order_seq, price, remain_qty
        FROM ORDERS
       WHERE stock_code = p_stock_code
         AND side = CASE p_side WHEN 'BUY' THEN 'SELL' ELSE 'BUY' END
         AND status IN ('OPEN', 'PARTIAL')
         AND order_type = 'LIMIT'
         AND (p_order_type = 'MARKET'
              OR (p_side = 'BUY'  AND price <= p_price)
              OR (p_side = 'SELL' AND price >= p_price))
       ORDER BY CASE WHEN p_side = 'BUY'  THEN price END ASC,
                CASE WHEN p_side = 'SELL' THEN price END DESC,
                order_seq;
  BEGIN
    BEGIN
      SELECT trade_status, upper_limit, lower_limit
        INTO v_trade_status, v_upper_limit, v_lower_limit
        FROM STOCK
       WHERE stock_code = p_stock_code
         FOR UPDATE;
    EXCEPTION
      WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-20004, '없는 종목입니다: ' || p_stock_code);
    END;

    IF p_action IS NULL OR p_action NOT IN ('NEW', 'CANCEL') THEN
      RAISE_APPLICATION_ERROR(-20009, '작업 구분은 NEW 또는 CANCEL이어야 합니다.');
    END IF;

    IF p_action = 'NEW' THEN
      BEGIN
        SELECT status INTO v_broker_status
          FROM BROKER
         WHERE broker_code = p_broker_code;
      EXCEPTION
        WHEN NO_DATA_FOUND THEN
          v_broker_status := NULL;
      END;
      IF v_broker_status IS NULL OR v_broker_status <> 'ACTIVE' THEN
        RAISE_APPLICATION_ERROR(-20001, '거래에 참가할 수 없는 회원사입니다: ' || p_broker_code);
      END IF;

      IF v_trade_status <> 'NORMAL' THEN
        RAISE_APPLICATION_ERROR(-20002, '거래정지 종목에는 신규 주문을 낼 수 없습니다: ' || p_stock_code);
      END IF;

      IF (p_order_type = 'LIMIT'  AND p_price IS NULL)
         OR (p_order_type = 'MARKET' AND p_price IS NOT NULL) THEN
        RAISE_APPLICATION_ERROR(-20005, '지정가는 가격이 필요하고, 시장가는 가격을 넣지 않습니다.');
      END IF;

      IF p_order_type = 'LIMIT'
         AND (p_price < v_lower_limit OR p_price > v_upper_limit) THEN
        RAISE_APPLICATION_ERROR(-20003, '가격제한폭(' || v_lower_limit || ' ~ ' || v_upper_limit
                                        || '원)을 벗어난 가격입니다: ' || p_price);
      END IF;

      SELECT NVL(MAX(order_seq), 0) + 1
        INTO p_order_seq
        FROM ORDERS
       WHERE stock_code = p_stock_code;

      INSERT INTO ORDERS (stock_code, order_seq, broker_code, account_no, side, order_type,
                          price, qty, remain_qty, status, created_at, canceled_at)
      VALUES (p_stock_code, p_order_seq, p_broker_code, p_account_no, p_side, p_order_type,
              p_price, p_qty, p_qty, 'OPEN', SYSTIMESTAMP, NULL);

      v_remain := p_qty;
      OPEN c_book;
      LOOP
        FETCH c_book INTO v_book_seq, v_book_price, v_book_remain;
        EXIT WHEN c_book%NOTFOUND;

        IF v_remain < v_book_remain THEN
          v_trade_qty := v_remain;
        ELSE
          v_trade_qty := v_book_remain;
        END IF;

        IF p_side = 'BUY' THEN
          v_buy_seq  := p_order_seq;
          v_sell_seq := v_book_seq;
        ELSE
          v_buy_seq  := v_book_seq;
          v_sell_seq := p_order_seq;
        END IF;

        INSERT INTO TRADE (trade_id, stock_code, buy_order_seq, sell_order_seq, price, qty, traded_at)
        VALUES (SEQ_TRADE.NEXTVAL, p_stock_code, v_buy_seq, v_sell_seq,
                v_book_price, v_trade_qty, SYSTIMESTAMP);

        v_remain     := v_remain - v_trade_qty;
        v_trade_cnt  := v_trade_cnt + 1;
        v_filled_qty := v_filled_qty + v_trade_qty;
        v_amount     := v_amount + v_book_price * v_trade_qty;

        EXIT WHEN v_remain = 0;
      END LOOP;
      CLOSE c_book;

      IF p_order_type = 'MARKET' AND v_remain > 0 THEN
        UPDATE ORDERS
           SET status      = 'CANCELED',
               canceled_at = SYSTIMESTAMP
         WHERE stock_code = p_stock_code
           AND order_seq  = p_order_seq;
      END IF;

    ELSE
      BEGIN
        SELECT broker_code, status
          INTO v_order_broker, v_order_status
          FROM ORDERS
         WHERE stock_code = p_stock_code
           AND order_seq  = p_order_seq;
      EXCEPTION
        WHEN NO_DATA_FOUND THEN
          RAISE_APPLICATION_ERROR(-20011, '취소할 주문이 없습니다: ' || p_stock_code || ' #' || p_order_seq);
      END;

      IF v_order_broker <> p_broker_code THEN
        RAISE_APPLICATION_ERROR(-20011, '다른 회원사의 주문은 취소할 수 없습니다.');
      END IF;

      IF v_order_status NOT IN ('OPEN', 'PARTIAL') THEN
        RAISE_APPLICATION_ERROR(-20010, '이미 ' || v_order_status || ' 상태라 취소할 수 없습니다.');
      END IF;

      UPDATE ORDERS
         SET status      = 'CANCELED',
             canceled_at = SYSTIMESTAMP
       WHERE stock_code = p_stock_code
         AND order_seq  = p_order_seq
         AND status IN ('OPEN', 'PARTIAL');

      IF SQL%NOTFOUND THEN
        RAISE_APPLICATION_ERROR(-20010, '취소할 수 없는 주문입니다.');
      END IF;
    END IF;

    SP_SURVEIL_STOCK(p_stock_code, p_order_seq, p_alert_cnt, p_warning_level);

    p_trade_cnt  := v_trade_cnt;
    p_filled_qty := v_filled_qty;
    IF v_filled_qty > 0 THEN
      p_avg_price := ROUND(v_amount / v_filled_qty, 2);
    ELSE
      p_avg_price := NULL;
    END IF;
  END SP_PROCESS_ORDER;

  PROCEDURE SP_OPEN_MARKET AS
    v_stock_code  STOCK.stock_code%TYPE;

    CURSOR c_stock IS
      SELECT stock_code
        FROM STOCK
       ORDER BY stock_code
         FOR UPDATE;
  BEGIN
    OPEN c_stock;

    UPDATE ORDERS
       SET status      = 'CANCELED',
           canceled_at = SYSTIMESTAMP
     WHERE status IN ('OPEN', 'PARTIAL');

    LOOP
      FETCH c_stock INTO v_stock_code;
      EXIT WHEN c_stock%NOTFOUND;

      UPDATE STOCK
         SET base_price    = current_price,
             upper_limit   = ROUND(current_price * (1 + C_LIMIT_RATE)),
             lower_limit   = ROUND(current_price * (1 - C_LIMIT_RATE)),
             ref_price     = current_price,
             open_price    = NULL,
             high_price    = NULL,
             low_price     = NULL,
             acc_volume    = 0,
             trade_status  = 'NORMAL',
             warning_level = 'NONE'
       WHERE stock_code = v_stock_code;
    END LOOP;
    CLOSE c_stock;

    UPDATE BROKER
       SET alert_count = 0;
  END SP_OPEN_MARKET;

END PKG_EXCHANGE;
/

SELECT object_name, object_type, status
  FROM user_objects
 WHERE object_name = 'PKG_EXCHANGE'
 ORDER BY object_type;
