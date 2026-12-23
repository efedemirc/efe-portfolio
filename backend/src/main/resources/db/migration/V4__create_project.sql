CREATE TABLE project (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(150) NOT NULL,
    description  TEXT         NOT NULL,
    technologies TEXT         NOT NULL,   -- one technology per line
    github_url   VARCHAR(300),
    sort_order   INTEGER      NOT NULL    -- lowest first, chosen by hand
);

INSERT INTO project (title, description, technologies, github_url, sort_order)
VALUES
    (
        'Dysarthria Detection from Speech',
        'Machine learning pipeline that screens short voice recordings for dysarthria, a motor speech disorder. '
            || 'Tested only on speakers the model had never heard. Pause and rhythm features alone worked better '
            || 'than the full feature set (macro-F1 0.70 vs. 0.65), although 15 speakers is a small sample. '
            || 'Built for my B.Sc. thesis with a collaborator''s audio analysis engine, which I extended.',
        'Python
scikit-learn
librosa
SHAP',
        'https://github.com/efedemirc/dysarthria-detection',
        10
    ),
    (
        'Fake News Detection: What Is the Model Really Learning?',
        'My models reached about 99% accuracy on a popular Kaggle dataset, which looked too good, so I investigated. '
            || 'The dataset itself is flawed: it mostly separates publishers, and a single rule that looks for '
            || '"(Reuters)" scores about 99.5% on its own. High accuracy here does not show that a model can '
            || 'detect false news.',
        'Python
PyTorch
scikit-learn
pandas',
        'https://github.com/efedemirc/Machine_Learning_Fake_News_Detector',
        20
    ),
    (
        'Portfolio Website',
        'The site you are looking at. Content is stored in PostgreSQL and served to a React frontend by a '
            || 'Spring Boot REST API, with integration tests against a real database.',
        'Java
Spring Boot
PostgreSQL
React
TypeScript
Docker',
        'https://github.com/efedemirc/efe-portfolio',
        30
    );
