CREATE OR REPLACE TRIGGER TRG_TRADE_AI
AFTER INSERT ON TRADE
FOR EACH ROW
DECLARE
  v_aggr_seq      ORDERS.order_seq%TYPE;
  v_aggr_qty      ORDERS.qty%TYPE;
  v_aggr_remain   ORDERS.remain_qty%TYPE;
  v_buy_broker    ORDERS.broker_code%TYPE;
  v_buy_account   ORDERS.account_no%TYPE;
  v_sell_broker   ORDERS.broker_code%TYPE;
  v_sell_account  ORDERS.account_no%TYPE;
BEGIN
  UPDATE ORDERS
     SET remain_qty = remain_qty - :NEW.qty
   WHERE stock_code = :NEW.stock_code
     AND order_seq IN (:NEW.buy_order_seq, :NEW.sell_order_seq);

  v_aggr_seq := GREATEST(:NEW.buy_order_seq, :NEW.sell_order_seq);

  SELECT qty, remain_qty
    INTO v_aggr_qty, v_aggr_remain
    FROM ORDERS
   WHERE stock_code = :NEW.stock_code
     AND order_seq  = v_aggr_seq;

  UPDATE STOCK
     SET ref_price     = CASE WHEN v_aggr_qty - v_aggr_remain = :NEW.qty
                              THEN current_price
                              ELSE ref_price END,
         current_price = :NEW.price,
         open_price    = NVL(open_price, :NEW.price),
         high_price    = CASE WHEN high_price IS NULL OR :NEW.price > high_price
                              THEN :NEW.price ELSE high_price END,
         low_price     = CASE WHEN low_price IS NULL OR :NEW.price < low_price
                              THEN :NEW.price ELSE low_price END,
         acc_volume    = acc_volume + :NEW.qty
   WHERE stock_code = :NEW.stock_code;

  SELECT broker_code, account_no
    INTO v_buy_broker, v_buy_account
    FROM ORDERS
   WHERE stock_code = :NEW.stock_code
     AND order_seq  = :NEW.buy_order_seq;

  SELECT broker_code, account_no
    INTO v_sell_broker, v_sell_account
    FROM ORDERS
   WHERE stock_code = :NEW.stock_code
     AND order_seq  = :NEW.sell_order_seq;

  IF v_buy_broker = v_sell_broker AND v_buy_account = v_sell_account THEN
    INSERT INTO SURV_ALERT (alert_id, stock_code, ref_order_seq, ref_trade_id,
                            alert_type, detail, detected_at)
    VALUES (SEQ_ALERT.NEXTVAL, :NEW.stock_code, v_aggr_seq, :NEW.trade_id,
            'WASH_TRADE',
            '같은 계좌끼리 체결 (매수 #' || :NEW.buy_order_seq || ' / 매도 #' || :NEW.sell_order_seq
              || ', ' || :NEW.qty || '주 @ ' || :NEW.price || '원)',
            SYSTIMESTAMP);
  END IF;
END;
/

CREATE OR REPLACE TRIGGER TRG_ORDER_STATUS_BU
BEFORE UPDATE OF remain_qty ON ORDERS
FOR EACH ROW
BEGIN
  IF :NEW.remain_qty = 0 THEN
    :NEW.status := 'FILLED';
  ELSIF :NEW.remain_qty < :NEW.qty THEN
    :NEW.status := 'PARTIAL';
  END IF;
END;
/

CREATE OR REPLACE TRIGGER TRG_ORDER_BOOK_AIU
AFTER INSERT OR UPDATE ON ORDERS
FOR EACH ROW
DECLARE
  v_old_qty  NUMBER := 0;
  v_new_qty  NUMBER := 0;
  v_delta    NUMBER;
BEGIN
  IF :NEW.status IN ('OPEN', 'PARTIAL') AND :NEW.order_type = 'LIMIT' THEN
    v_new_qty := :NEW.remain_qty;
  END IF;

  IF UPDATING THEN
    IF :OLD.status IN ('OPEN', 'PARTIAL') AND :OLD.order_type = 'LIMIT' THEN
      v_old_qty := :OLD.remain_qty;
    END IF;
  END IF;

  v_delta := v_new_qty - v_old_qty;

  IF v_delta <> 0 THEN
    IF :NEW.side = 'BUY' THEN
      UPDATE STOCK
         SET total_bid_qty = total_bid_qty + v_delta
       WHERE stock_code = :NEW.stock_code;
    ELSE
      UPDATE STOCK
         SET total_ask_qty = total_ask_qty + v_delta
       WHERE stock_code = :NEW.stock_code;
    END IF;
  END IF;
END;
/

CREATE OR REPLACE TRIGGER TRG_STOCK_PRICE_AU
AFTER UPDATE OF current_price ON STOCK
FOR EACH ROW
DECLARE
  C_JUMP_RATE  CONSTANT NUMBER := 0.03;
  v_order_seq  ORDERS.order_seq%TYPE;
BEGIN
  IF :NEW.ref_price > 0
     AND ABS(:OLD.current_price - :NEW.ref_price) / :NEW.ref_price <  C_JUMP_RATE
     AND ABS(:NEW.current_price - :NEW.ref_price) / :NEW.ref_price >= C_JUMP_RATE THEN

    SELECT MAX(order_seq)
      INTO v_order_seq
      FROM ORDERS
     WHERE stock_code = :NEW.stock_code;

    INSERT INTO SURV_ALERT (alert_id, stock_code, ref_order_seq, ref_trade_id,
                            alert_type, detail, detected_at)
    VALUES (SEQ_ALERT.NEXTVAL, :NEW.stock_code, v_order_seq, NULL,
            'PRICE_JUMP',
            '주문 진입 직전 ' || :NEW.ref_price || '원 -> ' || :NEW.current_price || '원 ('
              || ROUND((:NEW.current_price - :NEW.ref_price) / :NEW.ref_price * 100, 2) || '%)',
            SYSTIMESTAMP);
  END IF;
END;
/

CREATE OR REPLACE TRIGGER TRG_ALERT_AI
AFTER INSERT ON SURV_ALERT
FOR EACH ROW
BEGIN
  UPDATE BROKER
     SET alert_count = alert_count + 1
   WHERE broker_code = (SELECT broker_code
                          FROM ORDERS
                         WHERE stock_code = :NEW.stock_code
                           AND order_seq  = :NEW.ref_order_seq);
END;
/

SELECT t.trigger_name, t.table_name, t.status, o.status AS compile_status
  FROM user_triggers t
  JOIN user_objects  o ON o.object_name = t.trigger_name AND o.object_type = 'TRIGGER'
 ORDER BY t.table_name, t.trigger_name;
