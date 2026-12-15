-- 商品列表页需要展示缩略图。image_url 存站内相对路径，换域名不用改数据。
ALTER TABLE product ADD COLUMN image_url varchar(200) NOT NULL DEFAULT '';

UPDATE product SET image_url = '/images/iphone17.jpg'   WHERE id IN (1, 3);
UPDATE product SET image_url = '/images/macbookpro.jpg' WHERE id IN (2, 4);
