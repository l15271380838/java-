-- Phase 8 keeps the read model in MySQL and adds indexes for the selective filters.
-- Name/SKU contains searches still need EXPLAIN review because a leading wildcard
-- cannot use a normal B-Tree index efficiently.
ALTER TABLE `pms_product`
  ADD KEY `idx_pms_product_status_category_price_id` (`status`, `category_id`, `price`, `id`),
  ADD KEY `idx_pms_product_status_stock_id` (`status`, `stock`, `id`);
