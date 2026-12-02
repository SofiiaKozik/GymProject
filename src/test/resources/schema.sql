CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       username VARCHAR(100) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       is_active BOOLEAN NOT NULL);

CREATE TABLE training_types (
                                id UUID PRIMARY KEY,
                                training_type_name VARCHAR(100) NOT NULL);

CREATE TABLE trainees (
                          id UUID PRIMARY KEY,
                          date_of_birth DATE NULL,
                          address VARCHAR(255) NULL,
                          user_id UUID NOT NULL UNIQUE,
                          CONSTRAINT fk_trainees_user
                              FOREIGN KEY (user_id) REFERENCES users(id));

CREATE TABLE trainers (
                          id UUID PRIMARY KEY,
                          specialization_id UUID NOT NULL,
                          user_id UUID NOT NULL UNIQUE,
                          CONSTRAINT fk_trainers_specialization
                              FOREIGN KEY (specialization_id) REFERENCES training_types(id),
                          CONSTRAINT fk_trainers_user
                              FOREIGN KEY (user_id) REFERENCES users(id));

CREATE TABLE trainings (
                           id UUID PRIMARY KEY,
                           trainee_id UUID NOT NULL,
                           trainer_id UUID NOT NULL,
                           training_name VARCHAR(150) NOT NULL,
                           training_type_id UUID NOT NULL,
                           training_date DATE NOT NULL,
                           training_duration INT NOT NULL,
                           CONSTRAINT fk_trainings_trainee
                               FOREIGN KEY (trainee_id) REFERENCES trainees(id) ON DELETE CASCADE,
                           CONSTRAINT fk_trainings_trainer
                               FOREIGN KEY (trainer_id) REFERENCES trainers(id),
                           CONSTRAINT fk_trainings_training_type
                               FOREIGN KEY (training_type_id) REFERENCES training_types(id));

CREATE TABLE trainee_trainers (
                                  trainee_id UUID NOT NULL,
                                  trainer_id UUID NOT NULL,
                                  CONSTRAINT pk_trainee_trainers
                                      PRIMARY KEY (trainee_id, trainer_id),
                                  CONSTRAINT fk_trainee_trainers_trainee
                                      FOREIGN KEY (trainee_id) REFERENCES trainees(id) ON DELETE CASCADE,
                                  CONSTRAINT fk_trainee_trainers_trainer
                                      FOREIGN KEY (trainer_id) REFERENCES trainers(id) ON DELETE CASCADE);
