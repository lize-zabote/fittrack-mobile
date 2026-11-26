-- Catalogo pre-carregado de modalidades (valores MET: Ainsworth et al., 2011) e exercicios.

INSERT INTO modalidade (nome, categoria, met) VALUES
    ('Musculação', 'FORCA', 5.0),
    ('Corrida', 'AEROBICO', 9.8),
    ('Caminhada', 'AEROBICO', 3.5),
    ('Ciclismo', 'AEROBICO', 7.5),
    ('Natação', 'AEROBICO', 6.0),
    ('Funcional', 'MISTO', 5.5),
    ('Yoga', 'FLEXIBILIDADE', 2.5);

INSERT INTO exercicio (id_modalidade, nome, grupo_muscular, descricao)
SELECT m.id_modalidade, e.nome, e.grupo, e.descricao
FROM modalidade m
JOIN (
    SELECT 'Musculação' AS modalidade, 'Agachamento livre' AS nome, 'Pernas' AS grupo, 'Agachamento com barra livre.' AS descricao
    UNION ALL SELECT 'Musculação', 'Leg press 45°', 'Pernas', 'Pressão de pernas na máquina inclinada.'
    UNION ALL SELECT 'Musculação', 'Cadeira extensora', 'Pernas', 'Extensão de joelhos na máquina.'
    UNION ALL SELECT 'Musculação', 'Stiff', 'Posterior de coxa', 'Levantamento com pernas semiestendidas.'
    UNION ALL SELECT 'Musculação', 'Panturrilha em pé', 'Panturrilha', 'Elevação de calcanhares.'
    UNION ALL SELECT 'Musculação', 'Supino reto', 'Peito', 'Supino com barra no banco reto.'
    UNION ALL SELECT 'Musculação', 'Crucifixo', 'Peito', 'Abertura com halteres.'
    UNION ALL SELECT 'Musculação', 'Remada curvada', 'Costas', 'Remada com barra, tronco inclinado.'
    UNION ALL SELECT 'Musculação', 'Puxada frontal', 'Costas', 'Puxada na polia alta.'
    UNION ALL SELECT 'Musculação', 'Desenvolvimento com halteres', 'Ombros', 'Elevação de halteres acima da cabeça.'
    UNION ALL SELECT 'Musculação', 'Rosca direta', 'Bíceps', 'Flexão de cotovelos com barra.'
    UNION ALL SELECT 'Musculação', 'Tríceps na polia', 'Tríceps', 'Extensão de cotovelos na polia.'
    UNION ALL SELECT 'Musculação', 'Abdominal', 'Abdômen', 'Flexão de tronco.'
    UNION ALL SELECT 'Corrida', 'Corrida contínua', 'Cardio', 'Corrida em ritmo constante.'
    UNION ALL SELECT 'Corrida', 'Corrida intervalada', 'Cardio', 'Tiros alternados com recuperação.'
    UNION ALL SELECT 'Corrida', 'Corrida leve', 'Cardio', 'Ritmo confortável de recuperação.'
    UNION ALL SELECT 'Caminhada', 'Caminhada leve', 'Cardio', 'Caminhada em ritmo tranquilo.'
    UNION ALL SELECT 'Caminhada', 'Caminhada acelerada', 'Cardio', 'Caminhada em ritmo forte.'
    UNION ALL SELECT 'Ciclismo', 'Pedalada contínua', 'Cardio', 'Pedalada em ritmo constante.'
    UNION ALL SELECT 'Ciclismo', 'Pedalada intervalada', 'Cardio', 'Alternância de esforço e recuperação.'
    UNION ALL SELECT 'Natação', 'Nado crawl', 'Corpo todo', 'Nado livre.'
    UNION ALL SELECT 'Natação', 'Nado costas', 'Corpo todo', 'Nado de costas.'
    UNION ALL SELECT 'Natação', 'Nado peito', 'Corpo todo', 'Nado de peito.'
    UNION ALL SELECT 'Funcional', 'Burpee', 'Corpo todo', 'Agachamento, prancha e salto.'
    UNION ALL SELECT 'Funcional', 'Prancha', 'Abdômen', 'Sustentação isométrica.'
    UNION ALL SELECT 'Funcional', 'Agachamento com salto', 'Pernas', 'Agachamento explosivo.'
    UNION ALL SELECT 'Funcional', 'Mountain climber', 'Corpo todo', 'Corrida em prancha.'
    UNION ALL SELECT 'Yoga', 'Saudação ao sol', 'Corpo todo', 'Sequência de posturas encadeadas.'
    UNION ALL SELECT 'Yoga', 'Postura do guerreiro', 'Pernas', 'Postura de força e equilíbrio.'
    UNION ALL SELECT 'Yoga', 'Postura da criança', 'Costas', 'Postura de relaxamento.'
) e ON e.modalidade = m.nome;
