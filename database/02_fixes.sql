drop table sizes cascade;

create table sizes (
  id int generated always as identity primary key,
  name text not null,
  volume_ml int not null,
  extra_price int not null default 0
);
insert into sizes (name, volume_ml, extra_price) values
 ('XS',150,0), ('S',250,0), ('M',350,40), ('L',450,80);

create table product_sizes (
  product_id int references products(id) on delete cascade,
  size_id int references sizes(id) on delete cascade,
  primary key (product_id, size_id)
);

-- эспрессо: только XS
insert into product_sizes
select p.id, s.id from products p, sizes s
where p.name = 'Эспрессо' and s.name = 'XS';

-- флэт уайт: S и M
insert into product_sizes
select p.id, s.id from products p, sizes s
where p.name = 'Флэт уайт' and s.name in ('S','M');

-- остальные напитки: S, M, L
insert into product_sizes
select p.id, s.id from products p, sizes s
where p.category_id in (1,2,3)
  and p.name not in ('Эспрессо','Флэт уайт')
  and s.name in ('S','M','L');

-- вернуть связи, которые удалил cascade
alter table cart_items  add foreign key (size_id) references sizes(id);
alter table order_items add foreign key (size_id) references sizes(id);

-- доступ на чтение
alter table sizes enable row level security;
alter table product_sizes enable row level security;
create policy "read sizes" on sizes for select using (true);
create policy "read product_sizes" on product_sizes for select using (true);

-- Размеры: общий справочник + связь с товарами
drop table if exists product_sizes cascade;
drop table if exists sizes cascade;

create table sizes (
  id int generated always as identity primary key,
  name text not null,
  volume_ml int not null,
  extra_price int not null default 0
);
insert into sizes (name, volume_ml, extra_price) values
  ('XS', 150, 0), ('S', 250, 0), ('M', 350, 40), ('L', 450, 80);

create table product_sizes (
  product_id int references products(id) on delete cascade,
  size_id int references sizes(id) on delete cascade,
  primary key (product_id, size_id)
);

-- эспрессо: только XS
insert into product_sizes
select p.id, s.id from products p, sizes s
where p.name = 'Эспрессо' and s.name = 'XS';

-- флэт уайт: S и M
insert into product_sizes
select p.id, s.id from products p, sizes s
where p.name = 'Флэт уайт' and s.name in ('S', 'M');

-- остальные напитки: S, M, L
insert into product_sizes
select p.id, s.id from products p, sizes s
where p.category_id in (1, 2, 3)
  and p.name not in ('Эспрессо', 'Флэт уайт')
  and s.name in ('S', 'M', 'L');

alter table cart_items  add foreign key (size_id) references sizes(id);
alter table order_items add foreign key (size_id) references sizes(id);

alter table sizes enable row level security;
alter table product_sizes enable row level security;
create policy "read sizes" on sizes for select using (true);
create policy "read product_sizes" on product_sizes for select using (true);

-- Права доступа
grant usage on schema public to anon, authenticated;

grant select on categories, products, sizes, product_sizes, milk_types, product_milk,
  coffee_shops, promotions, order_statuses to anon, authenticated;

grant select, update on profiles to authenticated;
grant select, insert on orders, order_items to authenticated;

-- новый заказ всегда создаётся в статусе 1 («Принят»)
drop policy if exists "own orders insert" on orders;
create policy "own orders insert" on orders for insert
  with check (auth.uid() = user_id and status_id = 1);

-- Статус заказа меняется по времени с момента оформления
create or replace function advance_order_statuses() returns void
language sql as $$
  update orders set status_id = case
    when now() - created_at < interval '1 minute'  then 1  -- Принят
    when now() - created_at < interval '2 minutes' then 2  -- Готовится
    when now() - created_at < interval '3 minutes' then 3  -- Готов
    else 4                                                  -- Выдан
  end
  where status_id < 4;
$$;

-- запускать каждую минуту
select cron.schedule('advance-orders', '* * * * *', 'select advance_order_statuses()');

-- Проверка
select
  (select count(*) from categories)    as categories,    -- 4
  (select count(*) from products)      as products,      -- 16
  (select count(*) from sizes)         as sizes,         -- 4
  (select count(*) from product_sizes) as product_sizes, -- 33
  (select count(*) from milk_types)    as milk_types,    -- 2
  (select count(*) from product_milk)  as product_milk,  -- 12
  (select count(*) from coffee_shops)  as shops,         -- 3
  (select count(*) from promotions)    as promotions,    -- 1
  (select count(*) from order_statuses) as statuses;     -- 4