CREATE DATABASE gym_local;
USE gym_local;

-- Table: Users (Gym Clients)
CREATE TABLE user_gym (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: Memberships
CREATE TABLE membership (
    membership_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    last_update_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    price DECIMAL(10,2) NOT NULL,
    duration_days INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at TIMESTAMP NULL
);

CREATE TABLE benefit (
    benefit_id INT AUTO_INCREMENT PRIMARY KEY,
    membership_id INT UNIQUE, -- Uno a uno con Membership
	access_to_discounted_products BOOLEAN DEFAULT FALSE, -- <--- NUEVO
    free_classes INT DEFAULT 0,       -- Número de clases gratuitas
    access_to_premium_area BOOLEAN DEFAULT FALSE,
    notes VARCHAR(255),               -- Descripción opcional del beneficio

    CONSTRAINT fk_membership_benefit FOREIGN KEY (membership_id)
        REFERENCES membership(membership_id)
        ON DELETE CASCADE
);

-- Table: User Membershipsusers (Tracks which membership a user has)
CREATE TABLE user_membership (
    user_membership_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    membership_id INT NOT NULL,
    start_date DATE NULL,
    end_date DATE NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    is_payment_confirmed BOOLEAN NULL DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES user_gym(user_id) ON DELETE CASCADE,
    FOREIGN KEY (membership_id) REFERENCES membership(membership_id) ON DELETE CASCADE
);

-- Table: Attendance (Records check-ins at the gym)
CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    check_in_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    check_out_time TIMESTAMP NULL, -- NULL initially, updated on check-out
    FOREIGN KEY (user_id) REFERENCES user_gym(user_id) ON DELETE CASCADE
);

-- Table: Employees
CREATE TABLE employee (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    role ENUM('receptionist', 'trainer', 'admin') NOT NULL,
    salary DECIMAL(10,2) NOT NULL,
    hire_date DATE NOT NULL
);

-- Table: Payments (Tracks user payments)
CREATE TABLE payment (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    user_membership_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_method ENUM('CASH', 'CARD', 'TRANSFER', 'OTHER') NOT NULL,
    FOREIGN KEY (user_membership_id) REFERENCES user_membership(user_membership_id) ON DELETE CASCADE
);

-- Table: Products (For gym sales, such as supplements or accessories)
CREATE TABLE product (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL,
    preferential_price DECIMAL(10,2), -- Solo visible si tiene beneficio
    has_discount BOOLEAN DEFAULT FALSE
);

-- Table: Sales (Tracks product sales)
CREATE TABLE sale (
    sale_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user_gym(user_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

-- Table: Personal Trainers
CREATE TABLE personal_trainer (
    trainer_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    hourly_rate DECIMAL(10,2) NOT NULL,
    max_private_clients INT NOT NULL,
    status ENUM('inactive', 'active_no_clients', 'active_accepting_clients') NOT NULL DEFAULT 'active_accepting_clients',
    available_hours TEXT NOT NULL  -- JSON format or time ranges
);

-- Table: User Personal Trainers (Tracks users who pay for a personal trainer)
CREATE TABLE user_personal_trainer (
    user_trainer_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    trainer_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user_gym(user_id) ON DELETE CASCADE,
    FOREIGN KEY (trainer_id) REFERENCES personal_trainers(trainer_id) ON DELETE CASCADE
);

-- Table: Classes (Different classes offered by the gym)
CREATE TABLE class (
    class_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    trainer_id INT NOT NULL,
    schedule DATETIME NOT NULL,
    difficulty ENUM('beginner', 'intermediate', 'advanced') NOT NULL,
    max_capacity INT NOT NULL,
    FOREIGN KEY (trainer_id) REFERENCES personal_trainers(trainer_id) ON DELETE CASCADE
);

-- Table: User Classes (Tracks user enrollments in classes)
CREATE TABLE user_class (
    user_class_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    class_id INT NOT NULL,
    status ENUM('registered', 'canceled', 'completed') DEFAULT 'registered',
    FOREIGN KEY (user_id) REFERENCES user_gym(user_id) ON DELETE CASCADE,
    FOREIGN KEY (class_id) REFERENCES classes(class_id) ON DELETE CASCADE
);
