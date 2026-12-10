DROP VIEW V_ORDER_BOOK;
DROP TABLE SURV_ALERT;
DROP TABLE TRADE;
DROP TABLE ORDERS;
DROP TABLE STOCK;
DROP TABLE BROKER;
DROP TABLE USERS;
DROP SEQUENCE SEQ_USER;
DROP SEQUENCE SEQ_TRADE;
DROP SEQUENCE SEQ_ALERT;

CREATE TABLE USERS (
  user_id        NUMBER          NOT NULL,
  login_id       VARCHAR2(30)    NOT NULL,
  password_hash  VARCHAR2(100)   NOT NULL,
  name           VARCHAR2(30)    NOT NULL,
  role           VARCHAR2(10)    NOT NULL,
  status         VARCHAR2(10)    DEFAULT 'ACTIVE'     NOT NULL,
  created_at     TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
  last_login_at  TIMESTAMP,
  CONSTRAINT pk_users          PRIMARY KEY (user_id),
  CONSTRAINT uq_users_login_id UNIQUE (login_id),
  CONSTRAINT ck_users_role     CHECK (role   IN ('ADMIN', 'USER')),
  CONSTRAINT ck_users_status   CHECK (status IN ('ACTIVE', 'LOCKED', 'RETIRED'))
);

CREATE TABLE BROKER (
  broker_code  CHAR(3)        NOT NULL,
  broker_name  VARCHAR2(50)   NOT NULL,
  status       VARCHAR2(10)   DEFAULT 'ACTIVE' NOT NULL,
  alert_count  NUMBER         DEFAULT 0        NOT NULL,
  CONSTRAINT pk_broker             PRIMARY KEY (broker_code),
  CONSTRAINT ck_broker_status      CHECK (status IN ('ACTIVE', 'SUSPENDED')),
  CONSTRAINT ck_broker_alert_count CHECK (alert_count >= 0)
);

CREATE TABLE STOCK (
  stock_code     CHAR(6)        NOT NULL,
  stock_name     VARCHAR2(50)   NOT NULL,
  base_price     NUMBER(12)     NOT NULL,
  upper_limit    NUMBER(12)     NOT NULL,
  lower_limit    NUMBER(12)     NOT NULL,
  current_price  NUMBER(12)     NOT NULL,
  open_price     NUMBER(12),
  high_price     NUMBER(12),
  low_price      NUMBER(12),
  acc_volume     NUMBER         DEFAULT 0 NOT NULL,
  total_bid_qty  NUMBER         DEFAULT 0 NOT NULL,
  total_ask_qty  NUMBER         DEFAULT 0 NOT NULL,
  ref_price      NUMBER(12),
  trade_status   VARCHAR2(10)   DEFAULT 'NORMAL' NOT NULL,
  warning_level  VARCHAR2(10)   DEFAULT 'NONE'   NOT NULL,
  CONSTRAINT pk_stock               PRIMARY KEY (stock_code),
  CONSTRAINT ck_stock_price_range   CHECK (0 < lower_limit AND lower_limit <= base_price AND base_price <= upper_limit),
  CONSTRAINT ck_stock_current_price CHECK (current_price > 0),
  CONSTRAINT ck_stock_qty           CHECK (acc_volume >= 0 AND total_bid_qty >= 0 AND total_ask_qty >= 0),
  CONSTRAINT ck_stock_trade_status  CHECK (trade_status  IN ('NORMAL', 'HALTED')),
  CONSTRAINT ck_stock_warning_level CHECK (warning_level IN ('NONE', 'CAUTION', 'WARNING', 'DANGER'))
);

CREATE TABLE ORDERS (
  stock_code   CHAR(6)        NOT NULL,
  order_seq    NUMBER         NOT NULL,
  broker_code  CHAR(3)        NOT NULL,
  account_no   VARCHAR2(20)   NOT NULL,
  side         VARCHAR2(4)    NOT NULL,
  order_type   VARCHAR2(6)    NOT NULL,
  price        NUMBER(12),
  qty          NUMBER         NOT NULL,
  remain_qty   NUMBER         NOT NULL,
  status       VARCHAR2(10)   DEFAULT 'OPEN'       NOT NULL,
  created_at   TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
  canceled_at  TIMESTAMP,
  CONSTRAINT pk_orders            PRIMARY KEY (stock_code, order_seq),
  CONSTRAINT fk_orders_stock      FOREIGN KEY (stock_code)  REFERENCES STOCK (stock_code),
  CONSTRAINT fk_orders_broker     FOREIGN KEY (broker_code) REFERENCES BROKER (broker_code),
  CONSTRAINT ck_orders_side       CHECK (side       IN ('BUY', 'SELL')),
  CONSTRAINT ck_orders_order_type CHECK (order_type IN ('LIMIT', 'MARKET')),
  CONSTRAINT ck_orders_status     CHECK (status     IN ('OPEN', 'PARTIAL', 'FILLED', 'CANCELED')),
  CONSTRAINT ck_orders_qty        CHECK (qty > 0),
  CONSTRAINT ck_orders_remain_qty CHECK (remain_qty BETWEEN 0 AND qty),
  CONSTRAINT ck_orders_price      CHECK ((order_type = 'LIMIT'  AND price > 0)
                                      OR (order_type = 'MARKET' AND price IS NULL)),
  CONSTRAINT ck_orders_canceled   CHECK ((status =  'CANCELED' AND canceled_at IS NOT NULL)
                                      OR (status <> 'CANCELED' AND canceled_at IS NULL))
);

CREATE TABLE TRADE (
  trade_id        NUMBER        NOT NULL,
  stock_code      CHAR(6)       NOT NULL,
  buy_order_seq   NUMBER        NOT NULL,
  sell_order_seq  NUMBER        NOT NULL,
  price           NUMBER(12)    NOT NULL,
  qty             NUMBER        NOT NULL,
  traded_at       TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_trade            PRIMARY KEY (trade_id),
  CONSTRAINT fk_trade_buy_order  FOREIGN KEY (stock_code, buy_order_seq)
                                 REFERENCES ORDERS (stock_code, order_seq),
  CONSTRAINT fk_trade_sell_order FOREIGN KEY (stock_code, sell_order_seq)
                                 REFERENCES ORDERS (stock_code, order_seq),
  CONSTRAINT ck_trade_price      CHECK (price > 0),
  CONSTRAINT ck_trade_qty        CHECK (qty > 0),
  CONSTRAINT ck_trade_diff_order CHECK (buy_order_seq <> sell_order_seq)
);

CREATE TABLE SURV_ALERT (
  alert_id       NUMBER          NOT NULL,
  stock_code     CHAR(6)         NOT NULL,
  ref_order_seq  NUMBER          NOT NULL,
  ref_trade_id   NUMBER,
  alert_type     VARCHAR2(15)    NOT NULL,
  detail         VARCHAR2(300),
  detected_at    TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_surv_alert             PRIMARY KEY (alert_id),
  CONSTRAINT fk_surv_alert_order       FOREIGN KEY (stock_code, ref_order_seq)
                                       REFERENCES ORDERS (stock_code, order_seq),
  CONSTRAINT fk_surv_alert_trade       FOREIGN KEY (ref_trade_id)
                                       REFERENCES TRADE (trade_id),
  CONSTRAINT uq_surv_alert_trade       UNIQUE (ref_trade_id),
  CONSTRAINT ck_surv_alert_type        CHECK (alert_type IN ('PRICE_JUMP', 'WASH_TRADE', 'SPOOFING')),
  CONSTRAINT ck_surv_alert_trade_ref   CHECK ((alert_type =  'WASH_TRADE' AND ref_trade_id IS NOT NULL)
                                           OR (alert_type <> 'WASH_TRADE' AND ref_trade_id IS NULL))
);

CREATE SEQUENCE SEQ_USER  START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_TRADE START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_ALERT START WITH 1 INCREMENT BY 1;

CREATE OR REPLACE VIEW V_ORDER_BOOK AS
SELECT stock_code,
       side,
       price,
       SUM(remain_qty) AS qty,
       COUNT(*)        AS order_cnt
  FROM ORDERS
 WHERE status IN ('OPEN', 'PARTIAL')
   AND order_type = 'LIMIT'
 GROUP BY stock_code, side, price;

SELECT table_name
  FROM user_tables
 WHERE table_name IN ('USERS', 'BROKER', 'STOCK', 'ORDERS', 'TRADE', 'SURV_ALERT')
 ORDER BY table_name;
