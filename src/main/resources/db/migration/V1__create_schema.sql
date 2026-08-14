-- =====================================================
-- V1: Core schema for single-seller e-commerce (PostgreSQL)
-- =====================================================

CREATE TABLE roles (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(100) NOT NULL,
                       email VARCHAR(150) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       phone VARCHAR(15),
                       role_id BIGINT NOT NULL,
                       enabled BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE addresses (
                           id BIGSERIAL PRIMARY KEY,
                           user_id BIGINT NOT NULL,
                           full_name VARCHAR(100) NOT NULL,
                           phone VARCHAR(15) NOT NULL,
                           address_line1 VARCHAR(255) NOT NULL,
                           address_line2 VARCHAR(255),
                           city VARCHAR(60) NOT NULL,
                           state VARCHAR(60) NOT NULL,
                           postal_code VARCHAR(10) NOT NULL,
                           country VARCHAR(60) NOT NULL DEFAULT 'India',
                           is_default BOOLEAN NOT NULL DEFAULT FALSE,
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(100) NOT NULL,
                            slug VARCHAR(120) NOT NULL UNIQUE,
                            parent_id BIGINT,
                            description TEXT,
                            image_url VARCHAR(500),
                            active BOOLEAN NOT NULL DEFAULT TRUE,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_categories_parent FOREIGN KEY (parent_id) REFERENCES categories(id)
);

CREATE TABLE brands (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(100) NOT NULL UNIQUE,
                        slug VARCHAR(120) NOT NULL UNIQUE,
                        logo_url VARCHAR(500),
                        active BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(150) NOT NULL,
                          slug VARCHAR(180) NOT NULL UNIQUE,
                          category_id BIGINT NOT NULL,
                          brand_id BIGINT,
                          short_description VARCHAR(300),
                          description TEXT,
                          seo_title VARCHAR(255),
                          seo_description VARCHAR(255),
                          featured BOOLEAN NOT NULL DEFAULT FALSE,
                          new_arrival BOOLEAN NOT NULL DEFAULT FALSE,
                          best_seller BOOLEAN NOT NULL DEFAULT FALSE,
                          status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id),
                          CONSTRAINT fk_products_brand FOREIGN KEY (brand_id) REFERENCES brands(id)
);

CREATE TABLE product_variants (
                                  id BIGSERIAL PRIMARY KEY,
                                  product_id BIGINT NOT NULL,
                                  sku VARCHAR(60) NOT NULL UNIQUE,
                                  size VARCHAR(30),
                                  color VARCHAR(30),
                                  mrp DECIMAL(10,2) NOT NULL,
                                  selling_price DECIMAL(10,2) NOT NULL,
                                  stock_quantity INT NOT NULL DEFAULT 0,
                                  barcode VARCHAR(100),
                                  weight DOUBLE PRECISION,
                                  active BOOLEAN NOT NULL DEFAULT TRUE,
                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  CONSTRAINT fk_variants_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE product_images (
                                id BIGSERIAL PRIMARY KEY,
                                product_id BIGINT NOT NULL,
                                variant_id BIGINT,
                                image_url VARCHAR(500) NOT NULL,
                                display_order INT NOT NULL DEFAULT 0,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                CONSTRAINT fk_images_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
                                CONSTRAINT fk_images_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id)
);

CREATE TABLE inventory (
                           id BIGSERIAL PRIMARY KEY,
                           variant_id BIGINT NOT NULL UNIQUE,
                           available_quantity INT NOT NULL DEFAULT 0,
                           reserved_quantity INT NOT NULL DEFAULT 0,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT fk_inventory_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id) ON DELETE CASCADE
);

CREATE TABLE carts (
                       id BIGSERIAL PRIMARY KEY,
                       user_id BIGINT NOT NULL UNIQUE,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT fk_carts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE cart_items (
                            id BIGSERIAL PRIMARY KEY,
                            cart_id BIGINT NOT NULL,
                            variant_id BIGINT NOT NULL,
                            quantity INT NOT NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_cartitems_cart FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,
                            CONSTRAINT fk_cartitems_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id),
                            CONSTRAINT uq_cart_variant UNIQUE (cart_id, variant_id)
);

CREATE TABLE wishlists (
                           id BIGSERIAL PRIMARY KEY,
                           user_id BIGINT NOT NULL UNIQUE,
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT fk_wishlists_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE wishlist_items (
                                id BIGSERIAL PRIMARY KEY,
                                wishlist_id BIGINT NOT NULL,
                                product_id BIGINT NOT NULL,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                CONSTRAINT fk_wishlistitems_wishlist FOREIGN KEY (wishlist_id) REFERENCES wishlists(id) ON DELETE CASCADE,
                                CONSTRAINT fk_wishlistitems_product FOREIGN KEY (product_id) REFERENCES products(id),
                                CONSTRAINT uq_wishlist_product UNIQUE (wishlist_id, product_id)
);

CREATE TABLE coupons (
                         id BIGSERIAL PRIMARY KEY,
                         code VARCHAR(40) NOT NULL UNIQUE,
                         description VARCHAR(500),
                         discount_type VARCHAR(20) NOT NULL,
                         discount_value DECIMAL(10,2) NOT NULL,
                         min_order_value DECIMAL(10,2) DEFAULT 0,
                         max_discount_amount DECIMAL(10,2),
                         usage_limit INT,
                         usage_per_user INT DEFAULT 1,
                         used_count INT NOT NULL DEFAULT 0,
                         valid_from TIMESTAMP NOT NULL,
                         valid_to TIMESTAMP NOT NULL,
                         active BOOLEAN NOT NULL DEFAULT TRUE,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        order_number VARCHAR(30) NOT NULL UNIQUE,
                        user_id BIGINT NOT NULL,
                        status VARCHAR(25) NOT NULL DEFAULT 'PLACED',
                        subtotal DECIMAL(10,2) NOT NULL,
                        discount DECIMAL(10,2) NOT NULL DEFAULT 0,
                        shipping_charge DECIMAL(10,2) NOT NULL DEFAULT 0,
                        tax DECIMAL(10,2) NOT NULL DEFAULT 0,
                        grand_total DECIMAL(10,2) NOT NULL,
                        payment_method VARCHAR(20) NOT NULL,
                        payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                        coupon_id BIGINT,
                        coupon_code VARCHAR(40),
                        shipping_full_name VARCHAR(100) NOT NULL,
                        shipping_phone VARCHAR(15) NOT NULL,
                        shipping_address_line1 VARCHAR(255) NOT NULL,
                        shipping_address_line2 VARCHAR(255),
                        shipping_city VARCHAR(60) NOT NULL,
                        shipping_state VARCHAR(60) NOT NULL,
                        shipping_postal_code VARCHAR(10) NOT NULL,
                        shipping_country VARCHAR(60) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id),
                        CONSTRAINT fk_orders_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id)
);

CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL,
                             product_id BIGINT,
                             variant_id BIGINT,
                             product_name_snapshot VARCHAR(255) NOT NULL,
                             sku_snapshot VARCHAR(60) NOT NULL,
                             size_snapshot VARCHAR(30),
                             color_snapshot VARCHAR(30),
                             price_snapshot DECIMAL(10,2) NOT NULL,
                             quantity INT NOT NULL,
                             line_total DECIMAL(10,2) NOT NULL,
                             CONSTRAINT fk_orderitems_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                             CONSTRAINT fk_orderitems_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL,
                             CONSTRAINT fk_orderitems_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id) ON DELETE SET NULL
);

CREATE TABLE payments (
                          id BIGSERIAL PRIMARY KEY,
                          order_id BIGINT NOT NULL UNIQUE,
                          payment_method VARCHAR(20) NOT NULL,
                          razorpay_order_id VARCHAR(255),
                          razorpay_payment_id VARCHAR(255),
                          razorpay_signature VARCHAR(500),
                          amount DECIMAL(10,2) NOT NULL,
                          currency VARCHAR(10) NOT NULL DEFAULT 'INR',
                          status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                          failure_reason VARCHAR(500),
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE TABLE coupon_usages (
                               id BIGSERIAL PRIMARY KEY,
                               coupon_id BIGINT NOT NULL,
                               user_id BIGINT NOT NULL,
                               order_id BIGINT,
                               used_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT fk_couponusage_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id),
                               CONSTRAINT fk_couponusage_user FOREIGN KEY (user_id) REFERENCES users(id),
                               CONSTRAINT fk_couponusage_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE reviews (
                         id BIGSERIAL PRIMARY KEY,
                         product_id BIGINT NOT NULL,
                         user_id BIGINT NOT NULL,
                         rating INT NOT NULL,
                         comment TEXT,
                         approved BOOLEAN NOT NULL DEFAULT TRUE,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT fk_reviews_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
                         CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                         CONSTRAINT uq_review_product_user UNIQUE (product_id, user_id)
);

CREATE TABLE returns (
                         id BIGSERIAL PRIMARY KEY,
                         order_id BIGINT NOT NULL,
                         user_id BIGINT NOT NULL,
                         reason VARCHAR(500) NOT NULL,
                         status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED',
                         refund_amount DECIMAL(10,2),
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT fk_returns_order FOREIGN KEY (order_id) REFERENCES orders(id),
                         CONSTRAINT fk_returns_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE return_items (
                              id BIGSERIAL PRIMARY KEY,
                              return_id BIGINT NOT NULL,
                              order_item_id BIGINT NOT NULL,
                              quantity INT NOT NULL,
                              reason VARCHAR(500),
                              CONSTRAINT fk_returnitems_return FOREIGN KEY (return_id) REFERENCES returns(id) ON DELETE CASCADE,
                              CONSTRAINT fk_returnitems_orderitem FOREIGN KEY (order_item_id) REFERENCES order_items(id)
);

CREATE TABLE shipments (
                           id BIGSERIAL PRIMARY KEY,
                           order_id BIGINT NOT NULL UNIQUE,
                           courier_name VARCHAR(100),
                           awb_number VARCHAR(100),
                           tracking_url VARCHAR(500),
                           status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                           shipped_at TIMESTAMP,
                           delivered_at TIMESTAMP,
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT fk_shipments_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

-- =====================================================
-- Indexes for frequently filtered/joined columns
-- =====================================================
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_variants_product ON product_variants(product_id);
CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orderitems_order ON order_items(order_id);
CREATE INDEX idx_reviews_product ON reviews(product_id);

-- =====================================================
-- Auto-update "updated_at" on row update (PostgreSQL needs a trigger)
-- =====================================================
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_addresses_updated_at BEFORE UPDATE ON addresses FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_categories_updated_at BEFORE UPDATE ON categories FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_brands_updated_at BEFORE UPDATE ON brands FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_products_updated_at BEFORE UPDATE ON products FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_variants_updated_at BEFORE UPDATE ON product_variants FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_inventory_updated_at BEFORE UPDATE ON inventory FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_carts_updated_at BEFORE UPDATE ON carts FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_cartitems_updated_at BEFORE UPDATE ON cart_items FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_coupons_updated_at BEFORE UPDATE ON coupons FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_orders_updated_at BEFORE UPDATE ON orders FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_payments_updated_at BEFORE UPDATE ON payments FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_reviews_updated_at BEFORE UPDATE ON reviews FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_returns_updated_at BEFORE UPDATE ON returns FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_shipments_updated_at BEFORE UPDATE ON shipments FOR EACH ROW EXECUTE FUNCTION set_updated_at();