CREATE TABLE orders (
    id UUID PRIMARY KEY,
    order_code VARCHAR(255) UNIQUE NOT NULL,
    status VARCHAR(50) NOT NULL,
    customer_name VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    version BIGINT
);

CREATE TABLE order_pizzas (
    order_id UUID NOT NULL,
    pizza_name VARCHAR(255) NOT NULL,
    CONSTRAINT fk_order FOREIGN KEY (order_id) REFERENCES orders (id)
);