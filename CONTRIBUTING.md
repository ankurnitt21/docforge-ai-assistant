# Contributing to DocForge AI Assistant

Thank you for your interest in improving DocForge! This document provides guidelines for contributing.

## Code Style

### Java
- Follow Google Java Style Guide
- Use 4-space indentation
- Maximum line length: 100 characters
- Use meaningful variable and method names

### JavaScript
- Use 2-space indentation
- Use `const` over `let` or `var`
- Use descriptive function names
- Add JSDoc comments for functions

## Git Workflow

1. **Create a branch** for your feature:
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make changes** and commit:
   ```bash
   git commit -m "Brief description of changes"
   ```

3. **Push to GitHub**:
   ```bash
   git push origin feature/your-feature-name
   ```

4. **Create Pull Request** on GitHub

## Commit Messages

Follow conventional commits:
- `feat:` New feature
- `fix:` Bug fix
- `docs:` Documentation changes
- `refactor:` Code refactoring
- `test:` Adding/updating tests
- `chore:` Maintenance tasks

Examples:
```
feat: Add support for DOCX file uploads
fix: Correct cosine similarity calculation
docs: Update README with new API endpoints
```

## Testing

Before submitting changes:
```bash
# Run tests
mvn test

# Check code coverage
mvn jacoco:report
```

## Documentation

- Update README.md for user-facing changes
- Update architecture documentation for structural changes
- Add JSDoc comments to public methods
- Include code examples for new features

## Pull Request Process

1. Update documentation if needed
2. Add tests for new features
3. Ensure all tests pass
4. Provide clear description of changes
5. Link related issues
6. Request review from maintainers

## Reporting Bugs

Include:
- Description of the bug
- Steps to reproduce
- Expected vs actual behavior
- Java/environment details
- Relevant logs/error messages

## Suggesting Enhancements

Include:
- Clear use case description
- Benefits of the enhancement
- Possible implementation approach
- Any alternative approaches

## Areas for Contribution

- **Documentation**: Improve guides and API docs
- **Testing**: Add unit and integration tests
- **Performance**: Optimize search and embedding operations
- **Features**: New document types, UI improvements
- **Bug Fixes**: Report and fix issues
- **Examples**: Add usage examples and tutorials

## Questions?

Feel free to open an issue for discussion!
