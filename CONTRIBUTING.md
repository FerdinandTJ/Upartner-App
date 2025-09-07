# Contributing to Campus Project Management System

Thank you for considering contributing to this project! Here are some guidelines:

## Getting Started

1. Fork the repository
2. Clone your fork: `git clone https://github.com/yourusername/JavaApp.git`
3. Create a feature branch: `git checkout -b feature/amazing-feature`
4. Make your changes
5. Test your changes thoroughly
6. Commit: `git commit -m 'Add amazing feature'`
7. Push: `git push origin feature/amazing-feature`
8. Open a Pull Request

## Development Setup

1. Install Java 24 JDK
2. Install MySQL 8.0
3. Set up database using `database_schema.sql`
4. Configure database connection in `DatabaseConfig.java`
5. Compile and run using provided scripts

## Code Style

- Follow Java naming conventions
- Add comments for complex logic
- Ensure proper exception handling
- Test new features thoroughly
- Use meaningful variable and method names
- Keep methods small and focused

## Reporting Issues

- Use GitHub Issues
- Provide detailed description
- Include steps to reproduce
- Mention your environment (Java version, OS, etc.)
- Include relevant error messages or logs

## Pull Request Process

1. Update README.md if needed
2. Add tests for new features
3. Ensure all tests pass
4. Update CHANGELOG.md
5. Make sure your code follows the project's style guidelines
6. Write clear, descriptive commit messages

## Types of Contributions

### Bug Fixes
- Fix existing functionality that isn't working as expected
- Include test cases that reproduce the bug

### New Features
- Add new functionality to the system
- Follow the existing MVC architecture
- Include proper documentation

### Documentation
- Improve existing documentation
- Add code comments
- Update README or other documentation files

### Performance Improvements
- Optimize existing code
- Reduce memory usage
- Improve response times

## Development Guidelines

### Database Changes
- Always provide migration scripts
- Update `database_schema.sql`
- Test with sample data

### UI Changes
- Follow existing Swing patterns
- Ensure proper layout management
- Test on different screen sizes

### Security
- Never commit passwords or sensitive data
- Use proper input validation
- Follow secure coding practices

## Testing

- Test all new functionality manually
- Verify database operations work correctly
- Test on different operating systems if possible
- Check for memory leaks in long-running operations

## Communication

- Be respectful and constructive
- Ask questions if you're unsure about something
- Provide context for your changes
- Be patient during the review process

Thank you for contributing! 🎓💻
