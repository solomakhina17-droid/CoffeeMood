create table categories (
  id int generated always as identity primary key,
  name text not null,
  icon text,
  sort_order int default 0
);

create table products (
  id int generated always as identity primary key,
  category_id int not null references categories(id),
  name text not null unique,
  description text,
  image text,
  base_price int not null
);

create table sizes (
  id int generated always as identity primary key,
  product_id int not null references products(id) on delete cascade,
  name text not null,
  volume_ml int,
  price int not null
);

create table milk_types (
  id int generated always as identity primary key,
  name text not null,
  extra_price int not null default 0
);

create table product_milk (
  product_id int references products(id) on delete cascade,
  milk_id int references milk_types(id) on delete cascade,
  primary key (product_id, milk_id)
);

create table coffee_shops (
  id int generated always as identity primary key,
  city text not null,
  address text not null,
  is_active boolean default true
);

create table promotions (
  id int generated always as identity primary key,
  title text not null,
  description text,
  image text,
  code text not null unique,
  discount_percent int not null,
  is_active boolean default true
);

create table profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text,
  email text
);

create table order_statuses (
  id int generated always as identity primary key,
  name text not null
);

create table orders (
  id int generated always as identity primary key,
  number int generated always as identity (start with 1045),
  user_id uuid not null references auth.users(id),
  shop_id int references coffee_shops(id),
  promo_id int references promotions(id),
  status_id int not null references order_statuses(id) default 1,
  total int not null,
  created_at timestamptz default now()
);

create table order_items (
  id int generated always as identity primary key,
  order_id int not null references orders(id) on delete cascade,
  product_id int not null references products(id),
  size_id int references sizes(id),
  milk_id int references milk_types(id),
  quantity int not null default 1,
  price int not null
);

create table cart_items (
  id int generated always as identity primary key,
  user_id uuid not null references auth.users(id) on delete cascade,
  product_id int not null references products(id),
  size_id int references sizes(id),
  milk_id int references milk_types(id),
  quantity int not null default 1
);

create function handle_new_user() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  insert into profiles (id, full_name, email)
  values (new.id, new.raw_user_meta_data->>'full_name', new.email);
  return new;
end; $$;

create trigger on_auth_user_created
after insert on auth.users
for each row execute function handle_new_user();

insert into categories (name, icon, sort_order) values
 ('Кофе',    'coffee.png',  1),
 ('Чай',     'tea.png',     2),
 ('Матча',   'matcha.png',  3),
 ('Десерты', 'dessert.png', 4);

insert into products (category_id, name, description, image, base_price) values
 -- Кофе
 (1, 'Эспрессо',   'Классический крепкий эспрессо.',                  'espresso.png',    120),
 (1, 'Американо',  'Эспрессо с горячей водой.',                       'americano.png',   150),
 (1, 'Капучино',   'Эспрессо, молоко и плотная молочная пена.',       'cappuccino.png',  200),
 (1, 'Латте',      'Нежный кофе с большим количеством молока.',       'latte.png',       210),
 (1, 'Флэт уайт',  'Двойной эспрессо с бархатистым молоком.',         'flatwhite.png',   230),
 (1, 'Раф',        'Сливочный кофе с ванильным сахаром.',             'raf.png',         260),
 -- Чай
 (2, 'Зелёный чай',     'Классический зелёный чай.',                  'green-tea.png',   150),
 (2, 'Чёрный чай',      'Крепкий чёрный чай.',                        'black-tea.png',   150),
 (2, 'Жасминовый чай',  'Зелёный чай с ароматом жасмина.',            'jasmine-tea.png', 160),
 (2, 'Облепиховый чай', 'Согревающий чай с облепихой и мёдом.',       'sea-buckthorn-tea.png', 180),
 -- Матча
 (3, 'Матча-латте',     'Классический матча латте. В составе только зелёный чай и молоко на ваш выбор.', 'matcha-latte.png', 250),
 (3, 'Матча фисташка',  'Матча латте с фисташковой пастой.',          'matcha-pistachio.png', 280),
 -- Десерты
 (4, 'Чизкейк', 'Нежный сливочный чизкейк.',          'cheesecake.png', 260),
 (4, 'Брауни',  'Шоколадное брауни с орехами.',       'brownie.png',    190),
 (4, 'Круассан','Свежий масляный круассан.',          'croissant.png',  150),
 (4, 'Маффин',  'Ванильный маффин с шоколадом.',      'muffin.png',     140);

-- Размеры (только у напитков)
insert into sizes (product_id, name, volume_ml, price)
select p.id, v.sname, v.vol, v.price
from products p
join (values
 ('Эспрессо','XS',150,120),

 ('Американо','S',250,150), ('Американо','M',350,180), ('Американо','L',450,210),
 ('Капучино','S',250,200), ('Капучино','M',350,240), ('Капучино','L',450,280),
 ('Латте','S',250,210),    ('Латте','M',350,250),    ('Латте','L',450,290),
 ('Флэт уайт','S',200,230),('Флэт уайт','M',300,270),
 ('Раф','S',250,260),      ('Раф','M',350,300),      ('Раф','L',450,340),

 ('Зелёный чай','S',300,150),     ('Зелёный чай','M',400,180),     ('Зелёный чай','L',500,210),
 ('Чёрный чай','S',300,150),      ('Чёрный чай','M',400,180),      ('Чёрный чай','L',500,210),
 ('Жасминовый чай','S',300,160),  ('Жасминовый чай','M',400,190),  ('Жасминовый чай','L',500,220),
 ('Облепиховый чай','S',300,180), ('Облепиховый чай','M',400,210), ('Облепиховый чай','L',500,240),

 ('Матча-латте','S',250,250),    ('Матча-латте','M',350,300),    ('Матча-латте','L',450,350),
 ('Матча фисташка','S',250,280), ('Матча фисташка','M',350,330), ('Матча фисташка','L',450,380)
) as v(pname, sname, vol, price) on p.name = v.pname;

-- Молоко
insert into milk_types (name, extra_price) values
 ('Классическое молоко', 0),
 ('Безлактозное молоко', 40);

-- Молоко доступно только для напитков с молоком
insert into product_milk (product_id, milk_id)
select p.id, m.id
from products p cross join milk_types m
where p.name in ('Капучино','Латте','Флэт уайт','Раф','Матча-латте','Матча фисташка');

insert into coffee_shops (city, address) values
 ('г. Москва', 'ул. Ленина, 12'),
 ('г. Москва', 'ул. Тверская, 8'),
 ('г. Москва', 'пр-т Мира, 25');

insert into promotions (title, description, image, code, discount_percent) values
 ('Сладкая пятница!', 'При покупке любого большого напитка десерт со скидкой 30%', 'sweet-friday.png', 'SWEET30', 30);

insert into order_statuses (name) values
 ('Принят'), ('Готовится'), ('Готов'), ('Выдан');

-- ---------- ДОСТУП (RLS) ----------

alter table categories     enable row level security;
alter table products       enable row level security;
alter table sizes          enable row level security;
alter table milk_types     enable row level security;
alter table product_milk   enable row level security;
alter table coffee_shops   enable row level security;
alter table promotions     enable row level security;
alter table order_statuses enable row level security;
alter table profiles       enable row level security;
alter table cart_items     enable row level security;
alter table orders         enable row level security;
alter table order_items    enable row level security;

create policy "read categories"     on categories     for select using (true);
create policy "read products"       on products       for select using (true);
create policy "read sizes"          on sizes          for select using (true);
create policy "read milk_types"     on milk_types     for select using (true);
create policy "read product_milk"   on product_milk   for select using (true);
create policy "read coffee_shops"   on coffee_shops   for select using (true);
create policy "read promotions"     on promotions     for select using (true);
create policy "read order_statuses" on order_statuses for select using (true);

create policy "own profile select" on profiles for select using (auth.uid() = id);
create policy "own profile update" on profiles for update using (auth.uid() = id);

create policy "own cart" on cart_items for all
  using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "own orders select" on orders for select using (auth.uid() = user_id);
create policy "own orders insert" on orders for insert with check (auth.uid() = user_id);

create policy "own order_items select" on order_items for select
  using (exists (select 1 from orders o where o.id = order_id and o.user_id = auth.uid()));
create policy "own order_items insert" on order_items for insert
  with check (exists (select 1 from orders o where o.id = order_id and o.user_id = auth.uid()));