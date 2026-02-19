DROP TABLE IF EXISTS ingredients;
DROP TABLE IF EXISTS recipes;

CREATE TABLE recipes (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(100) NOT NULL UNIQUE,
    description     VARCHAR(500),
    difficulty      VARCHAR(20)  NOT NULL,
    preparation_time INTEGER     NOT NULL,
    servings        INTEGER      NOT NULL
);

CREATE TABLE ingredients (
    id        BIGSERIAL PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    amount    DOUBLE PRECISION NOT NULL,
    unit      VARCHAR(20) NOT NULL,
    recipe_id BIGINT NOT NULL REFERENCES recipes(id) ON DELETE CASCADE
);

-- Seed data
INSERT INTO recipes (id, title, description, difficulty, preparation_time, servings)
VALUES
    (1, 'Spaghetti Carbonara', 'Classic Italian pasta dish. Cook spaghetti in salted boiling water until al dente. Crisp guanciale in a pan until golden. Whisk eggs with grated parmesan and pepper. Drain pasta, toss with guanciale, then stir in the egg mixture off heat until creamy. Serve immediately.', 'MEDIUM', 30, 4),
    (2, 'Tomato Basil Salad', 'Fresh and simple summer salad. Slice tomatoes into wedges and arrange on a plate. Tear fresh basil leaves over the tomatoes. Drizzle generously with olive oil and season with salt. Let sit for 5 minutes before serving to allow the flavors to meld.', 'EASY', 10, 2),
    (3, 'Pancakes', 'Fluffy breakfast pancakes. Mix flour and sugar in a bowl. Whisk together milk and eggs, then combine with the dry ingredients until just blended. Melt butter in a non-stick pan over medium heat. Pour small ladles of batter and cook until bubbles form on the surface. Flip and cook until golden brown.', 'EASY', 20, 3),
    (4, 'Garlic Butter Pasta', 'Quick and flavorful garlic pasta. Cook spaghetti in salted boiling water until al dente. Slice garlic thinly and sauté in olive oil and butter over low heat until golden. Toss drained pasta in the garlic butter sauce. Top with freshly grated parmesan and serve hot.', 'MEDIUM', 25, 4);

INSERT INTO ingredients (name, amount, unit, recipe_id)
VALUES
    -- Spaghetti Carbonara
    ('Spaghetti', 400, 'GRAM', 1),
    ('Eggs', 4, 'PIECE', 1),
    ('Parmesan', 100, 'GRAM', 1),
    ('Guanciale', 150, 'GRAM', 1),
    ('Pepper', 5, 'GRAM', 1),

    -- Tomato Basil Salad
    ('Tomatoes', 500, 'GRAM', 2),
    ('Basil', 5, 'PIECE', 2),
    ('Olive Oil', 30, 'ML', 2),
    ('Salt', 5, 'GRAM', 2),

    -- Pancakes
    ('Flour', 250, 'GRAM', 3),
    ('Milk', 300, 'ML', 3),
    ('Eggs', 2, 'PIECE', 3),
    ('Sugar', 30, 'GRAM', 3),
    ('Butter', 20, 'GRAM', 3),

    -- Garlic Butter Pasta
    ('Spaghetti', 500, 'GRAM', 4),
    ('Butter', 80, 'GRAM', 4),
    ('Garlic', 4, 'PIECE', 4),
    ('Parmesan', 50, 'GRAM', 4),
    ('Olive Oil', 20, 'ML', 4);

-- Reset sequence to avoid conflicts with seed data
SELECT setval('recipes_id_seq', (SELECT MAX(id) FROM recipes));
SELECT setval('ingredients_id_seq', (SELECT MAX(id) FROM ingredients));
