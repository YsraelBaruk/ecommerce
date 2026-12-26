insert into tb_products (product_id, product_name, price)
    values
        (1, 'Computer', 4500.50),
        (2, 'Smartphone', 2000.0),
        (3, 'Mouse', 230.00)
    ON CONFLICT (product_id) DO NOTHING;

insert into tb_tags (tag_id, name)
    values
        (1, 'Electronics'),
        (2, 'Home'),
        (3, 'Apple')
    ON CONFLICT (tag_id) DO NOTHING;

insert into tb_products_tags (product_id, tag_id)
    values
        (1, 1),
        (2, 3),
        (2, 1),
        (3, 1)
    ON CONFLICT (product_id, tag_id) DO NOTHING;