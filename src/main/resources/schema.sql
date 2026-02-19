
DROP TABLE IF EXISTS invoice_line;
DROP TABLE IF EXISTS invoice;
DROP TYPE IF EXISTS invoice_status;

CREATE TYPE invoice_status AS ENUM ('DRAFT', 'CONFIRMED', 'PAID');


CREATE TABLE invoice (
                         id SERIAL PRIMARY KEY,
                         customer_name VARCHAR(100) NOT NULL,
                         status invoice_status NOT NULL
);

CREATE TABLE invoice_line (
                              id SERIAL PRIMARY KEY,
                              invoice_id INT NOT NULL REFERENCES invoice(id) ON DELETE CASCADE,
                              label VARCHAR(100) NOT NULL,
                              quantity INT NOT NULL CHECK (quantity > 0),
                              unit_price NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0)
);

CREATE TABLE tax_config (
                            id SERIAL PRIMARY KEY,
                            label VARCHAR NOT NULL,
                            rate NUMERIC(5,2) NOT NULL
);
