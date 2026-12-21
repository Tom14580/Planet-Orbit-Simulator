# Planet Orbit Simulator



A Java-based 2D orbital mechanics simulator that models the gravitational interactions between planets using Newtonian physics. The application allows users to create and customise planets, simulate their motion in real time, and visualise the forces acting on them.

Originally developed as my A-Level Computer Science NEA project.

## Screenshots

The UI:
<img width="940" height="547" alt="image" src="https://github.com/user-attachments/assets/8471cf1e-032d-4df9-b894-071896258b2a" />

## Video Showcase:
https://youtu.be/iEUAVxH8n0E

## Features

- **Custom planet creation:** Create planets with configurable mass, radius, position, velocity and colour.
- **Predefined solar system planets:** Add any of the eight planets in our solar system with their predefined attributes.
- **Gravitational force visualisation:** Display force vectors acting on planets to help visualise gravitational interactions.
- **Orbital trails:** Display the trajectory of planets as they move through the simulation.
- **Adjustable simulation speed:** Control the simulation's time scale to observe orbital behaviour over different time periods.
- **Collision detection:** Collisions between planets cause visual and audio effects.
- **Kinetic energy graphing:** Plot a selected planet's kinetic energy against time graph in a separate window.

## Technical Implementation

**Language:** Java  
**GUI:** Java Swing

### Physics and Algorithms

The simulation uses Newton's law of universal gravitation to calculate the gravitational forces between planets.

For each planet, the resultant gravitational force is calculated by considering the contributions from the other planets in the simulation. The force is resolved into horizontal and vertical components, which are then used to calculate acceleration.

The simulation uses these acceleration values to update each planet's velocity and position, producing the resulting orbital motion.

### Object-Oriented Design

The application uses an object-oriented structure to separate responsibilities, including:

- Planet objects and their physical attributes.
- Simulation and physics calculations.
- Graphing and data visualisation.
- User interface components and interaction handling.

This separation makes the application easier to maintain and extend.

## Testing and Evaluation

Testing was carried out throughout development, followed by dedicated beta and robustness testing.

Testing included:
- Verifying gravitational force and position calculations.
- Testing input validation and boundary conditions.
- Stress testing with large numbers of planets.
- Testing complex gravitational interactions, including three-body scenarios.
- Running the application on different hardware.
- Gathering feedback from users, primarily A-Level Physics students.

Testing identified limitations in certain complex gravitational scenarios and collision detection. These findings informed the project's final evaluation and potential improvements.

## Development

The project was developed incrementally across eight development cycles, with each cycle introducing and testing a new set of features.

The eighth cycle was an additional feature beyond the original development plan, introducing kinetic energy graphing to provide another way of analysing planetary motion.

## What I Learned

Developing this project gave me practical experience in:

- Implementing mathematical algorithms into larger software.
- Designing object-oriented applications in Java.
- Building graphical interfaces using Java Swing.
- Handling user input, validation and edge cases.
- Testing, debugging and evaluating a substantial software project.
- Breaking a complex problem into smaller, manageable development stages.

## Documentation

The original A-Level coursework documentation is available in this repository. It contains the project analysis, design, development cycles, algorithms, testing evidence and final evaluation.

