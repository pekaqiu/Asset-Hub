CREATE DATABASE IF NOT EXISTS asset_hub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE asset_hub;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  username VARCHAR(50) NOT NULL UNIQUE,
  email VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(120) NOT NULL,
  display_name VARCHAR(50) NOT NULL,
  role VARCHAR(20) NOT NULL,
  enabled BIT NOT NULL,
  verified BIT NOT NULL,
  balance DECIMAL(10,2) NOT NULL,
  deleted BIT NOT NULL DEFAULT 0,
  deleted_at DATETIME(6),
  real_name VARCHAR(50),
  phone VARCHAR(50),
  bio VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  name VARCHAR(50) NOT NULL UNIQUE,
  description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS license_types (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  name VARCHAR(50) NOT NULL UNIQUE,
  description VARCHAR(500) NOT NULL
);

CREATE TABLE IF NOT EXISTS assets (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(1000) NOT NULL,
  asset_type VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  deleted BIT NOT NULL,
  engine_tags VARCHAR(255),
  cover_image VARCHAR(255),
  file_path VARCHAR(255),
  seller_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  license_type_id BIGINT NOT NULL,
  CONSTRAINT fk_assets_seller FOREIGN KEY (seller_id) REFERENCES users(id),
  CONSTRAINT fk_assets_category FOREIGN KEY (category_id) REFERENCES categories(id),
  CONSTRAINT fk_assets_license FOREIGN KEY (license_type_id) REFERENCES license_types(id)
);

CREATE TABLE IF NOT EXISTS asset_spec (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  asset_id BIGINT NOT NULL UNIQUE,
  format VARCHAR(50),
  texture_size VARCHAR(50),
  polygon_count VARCHAR(50),
  rig_support VARCHAR(100),
  animation_support VARCHAR(100),
  CONSTRAINT fk_asset_spec_asset FOREIGN KEY (asset_id) REFERENCES assets(id)
);

CREATE TABLE IF NOT EXISTS asset_media (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  asset_id BIGINT NOT NULL,
  media_url VARCHAR(255) NOT NULL,
  sort_order INT NOT NULL,
  CONSTRAINT fk_asset_media_asset FOREIGN KEY (asset_id) REFERENCES assets(id)
);

CREATE TABLE IF NOT EXISTS cart_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  user_id BIGINT NOT NULL,
  asset_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_cart_asset FOREIGN KEY (asset_id) REFERENCES assets(id)
);

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  order_no VARCHAR(40) NOT NULL UNIQUE,
  buyer_id BIGINT NOT NULL,
  order_status VARCHAR(20) NOT NULL,
  payment_status VARCHAR(20) NOT NULL,
  refund_status VARCHAR(20) NOT NULL,
  total_amount DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_orders_buyer FOREIGN KEY (buyer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  order_id BIGINT NOT NULL,
  asset_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id),
  CONSTRAINT fk_order_items_asset FOREIGN KEY (asset_id) REFERENCES assets(id)
);

CREATE TABLE IF NOT EXISTS payment_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  order_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  status VARCHAR(20) NOT NULL,
  remark VARCHAR(255),
  CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE IF NOT EXISTS download_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  user_id BIGINT NOT NULL,
  asset_id BIGINT NOT NULL,
  order_item_id BIGINT NOT NULL,
  CONSTRAINT fk_download_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_download_asset FOREIGN KEY (asset_id) REFERENCES assets(id),
  CONSTRAINT fk_download_order_item FOREIGN KEY (order_item_id) REFERENCES order_items(id)
);

CREATE TABLE IF NOT EXISTS review_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  asset_id BIGINT NOT NULL,
  reviewer_id BIGINT NOT NULL,
  decision VARCHAR(20) NOT NULL,
  comment VARCHAR(500) NOT NULL,
  CONSTRAINT fk_review_asset FOREIGN KEY (asset_id) REFERENCES assets(id),
  CONSTRAINT fk_review_user FOREIGN KEY (reviewer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS refund_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  order_id BIGINT NOT NULL,
  applicant_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL,
  reason VARCHAR(500) NOT NULL,
  reply VARCHAR(500),
  CONSTRAINT fk_refund_order FOREIGN KEY (order_id) REFERENCES orders(id),
  CONSTRAINT fk_refund_user FOREIGN KEY (applicant_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS notices (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  title VARCHAR(120) NOT NULL,
  content VARCHAR(1500) NOT NULL,
  status VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  user_id BIGINT NOT NULL,
  title VARCHAR(120) NOT NULL,
  content VARCHAR(500) NOT NULL,
  is_read BIT NOT NULL,
  CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id)
);
