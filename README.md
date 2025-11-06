# Form Builder with EventChains

A visual form builder demonstrating the **EventChains pattern** for two-way JSON/UI synchronization. Built with Java (Spring Boot) backend and Vanilla JavaScript frontend.

## 🎯 What is EventChains?

EventChains is a design pattern for building observable, composable sequential workflows. It provides:

- **Sequential Event Processing**: Discrete units of work executed in order
- **Composable Middleware**: Cross-cutting concerns (logging, validation, timing) without modifying business logic
- **Observable Pipelines**: See exactly what's happening at each step
- **Fault Tolerance**: Configurable error handling (strict/lenient modes)

## 🚀 The Problem This Solves

Visual builders face a fundamental challenge: **keeping JSON data and UI representation perfectly synchronized**. When a user drags a field, the JSON must update. When JSON changes, the UI must reflect it. Traditional approaches lead to:

- Brittle state management
- Difficult debugging
- Complex validation logic scattered everywhere
- Hard-to-test transformations

**EventChains solves this** by treating each transformation as a discrete, observable event with composable middleware for validation, logging, and error handling.

## 🏗️ Architecture

### Backend (Java + Spring Boot)

```
User Intent → EventChains Pipeline → Updated JSON Schema
              ↓
    [Audit Middleware]
    [Timing Middleware]
    [Validation Middleware]
              ↓
    [ValidateIntentEvent]
    [ApplyIntentEvent]
```

### Frontend (Vanilla JavaScript)

```
UI Action → REST API → Backend EventChains → JSON Response → UI Update
JSON Edit → REST API → Backend Validation → JSON Response → UI Render
```

### Two-Way Sync Flow

1. **UI → JSON**: User drags field → `add_field` intent → EventChains pipeline → JSON updated → UI re-rendered
2. **JSON → UI**: User edits JSON → PUT request → Schema validated → UI re-rendered

## 📁 Project Structure

```
formbuilder-eventchains/
├── src/main/java/com/rpdev/formbuilder/
│   ├── eventchains/              # EventChains core implementation
│   │   ├── EventChain.java       # Main orchestrator
│   │   ├── EventContext.java     # Shared state container
│   │   ├── ChainableEvent.java   # Event interface
│   │   ├── Middleware.java       # Middleware interface
│   │   ├── EventResult.java      # Event execution result
│   │   └── ExecuteDelegate.java  # Pipeline delegate
│   │
│   ├── events/                   # Form Builder events
│   │   ├── ValidateIntentEvent.java  # Validates user intents
│   │   └── ApplyIntentEvent.java     # Applies intents to schema
│   │
│   ├── middleware/               # Cross-cutting concerns
│   │   ├── TimingMiddleware.java     # Performance measurement
│   │   ├── ValidationMiddleware.java # Pre/post validation
│   │   └── AuditMiddleware.java      # Activity logging
│   │
│   ├── model/                    # Domain models
│   │   ├── FormSchema.java       # Canonical form definition
│   │   ├── UserIntent.java       # User action representation
│   │   └── FormBuilderContext.java  # Specialized context
│   │
│   ├── service/                  # Business logic
│   │   └── FormBuilderService.java   # Form management + EventChains
│   │
│   ├── controller/               # REST API
│   │   └── FormBuilderController.java
│   │
│   └── FormBuilderApplication.java   # Spring Boot main class
│
└── src/main/resources/static/    # Frontend
    ├── index.html                # Main UI
    ├── styles.css                # Styling
    └── app.js                    # Vanilla JavaScript logic
```

## 🔧 EventChains Core Implementation

### EventChain Class

```java
EventChain<FormBuilderContext> chain = EventChain.<FormBuilderContext>strict()
    .useMiddleware(new AuditMiddleware<>())
    .useMiddleware(new TimingMiddleware<>())
    .useMiddleware(new ValidationMiddleware<>())
    .addEvent(new ValidateIntentEvent())
    .addEvent(new ApplyIntentEvent());

ChainResult result = chain.execute(context);
```

### Middleware Pattern

Middleware wraps events in an "onion" pattern (LIFO execution):

```
AuditMiddleware (outermost)
  → TimingMiddleware
    → ValidationMiddleware (innermost)
      → Event.execute()
      ← Returns
    ← Validates result
  ← Logs timing
← Logs to audit trail
```

### Events

Each event implements `ChainableEvent<FormBuilderContext>`:

```java
public class ValidateIntentEvent implements ChainableEvent<FormBuilderContext> {
    @Override
    public EventResult execute(FormBuilderContext context) {
        UserIntent intent = context.getUserIntent();
        // Validation logic...
        return EventResult.ok("Intent validated");
    }
}
```

## 🎨 Features

### Visual Form Builder
- **Drag & Drop**: Drag fields from palette to canvas
- **Field Types**: Text, Number, Select (dropdown)
- **Field Properties**: Label, required flag, placeholder, options
- **Reordering**: Drag fields to reorder (future enhancement)

### Two-Way Sync
- **UI → JSON**: Drag field → JSON updates automatically
- **JSON → UI**: Edit JSON → Click "Update from JSON" → UI updates

### Activity Log
- Real-time log of all operations
- Shows EventChains pipeline execution
- Color-coded by success/error

### EventChains Features
- **Observable**: See every transformation step
- **Composable**: Add/remove middleware without changing events
- **Fault Tolerant**: Strict mode (halt on error) or Lenient mode (continue)
- **Auditable**: Complete audit trail of all changes

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.6+

### Build and Run

```bash
# Build the application
mvn clean package

# Run the application
java -jar target/formbuilder-eventchains-1.0.0.jar

# Or use Maven
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access the Form Builder

Open your browser and navigate to:
```
http://localhost:8080
```

## 📖 Usage

### 1. Drag Fields to Canvas
- Drag "Text Field", "Number Field", or "Select Field" from the left palette
- Drop onto the canvas in the center
- Field is added via EventChains pipeline

### 2. Edit Field Properties
- Click "Edit" button on any field
- Modify label, required flag, placeholder
- For select fields, add options (one per line)
- Click "Save" to apply changes

### 3. Edit JSON Directly
- Modify JSON in the right panel
- Click "Update from JSON" to sync UI
- JSON is validated before applying

### 4. View Activity Log
- See real-time log of all operations at the bottom
- Green entries = success
- Red entries = errors
- Shows EventChains middleware execution

## 🔌 API Endpoints

### Create Form
```bash
POST /api/forms?formId={formId}
```

### Get Form
```bash
GET /api/forms/{formId}
```

### Process Intent (UI → JSON)
```bash
POST /api/forms/{formId}/intent
Content-Type: application/json

{
  "action": "add_field",
  "fieldType": "text",
  "label": "Full Name",
  "required": true,
  "placeholder": "Enter your name"
}
```

**Supported Actions:**
- `add_field`: Add new field
- `remove_field`: Remove field by ID
- `edit_field`: Edit field properties
- `move_field`: Reorder field (future)

### Update Schema (JSON → UI)
```bash
PUT /api/forms/{formId}
Content-Type: application/json

{
  "type": "object",
  "title": "My Form",
  "fields": [...]
}
```

## 🧪 Testing the EventChains Pipeline

### Test Adding a Field

```bash
curl -X POST "http://localhost:8080/api/forms/test-form/intent" \
  -H "Content-Type: application/json" \
  -d '{
    "action": "add_field",
    "fieldType": "text",
    "label": "Email Address",
    "required": true,
    "placeholder": "your@email.com"
  }'
```

### Test Editing a Field

```bash
curl -X POST "http://localhost:8080/api/forms/test-form/intent" \
  -H "Content-Type: application/json" \
  -d '{
    "action": "edit_field",
    "fieldId": "field-id-here",
    "label": "Updated Label",
    "required": false
  }'
```

### Test Removing a Field

```bash
curl -X POST "http://localhost:8080/api/forms/test-form/intent" \
  -H "Content-Type: application/json" \
  -d '{
    "action": "remove_field",
    "fieldId": "field-id-here"
  }'
```

## 🎯 Key Concepts

### EventChains Pattern Benefits

1. **Observability**: Every transformation is logged and traceable
2. **Composability**: Add middleware without changing business logic
3. **Testability**: Events and middleware are isolated and unit-testable
4. **Maintainability**: Clear separation of concerns
5. **Extensibility**: Easy to add new events or middleware

### Why EventChains for Visual Builders?

Visual builders have complex state transformations:
- User actions → JSON updates
- JSON changes → UI updates
- Validation at multiple stages
- Undo/redo (future)
- Conflict resolution (future)

EventChains provides a structured, observable way to handle these transformations with guaranteed correctness.

## 🔮 Future Enhancements

- **Undo/Redo**: Snapshot middleware for state history
- **Real-time Collaboration**: WebSocket + CRDT middleware
- **Field Validation Rules**: Custom validation events
- **Form Templates**: Pre-built form schemas
- **Export Options**: Export to HTML, React, Vue
- **Drag to Reorder**: Reorder fields via drag-and-drop
- **More Field Types**: Date, file upload, rich text

## 📝 Technical Notes

### In-Memory Storage

This is a **proof-of-concept** implementation using in-memory storage. Data is lost when the application restarts. For production use, add a database layer.

### CORS Configuration

The API allows all origins (`@CrossOrigin(origins = "*")`) for development. Configure appropriately for production.

### EventChains vs Traditional Approaches

**Traditional:**
```java
public void addField(String formId, Field field) {
    // Validation mixed with business logic
    if (field.getType() == null) throw new Exception();
    
    // Business logic
    FormSchema schema = getSchema(formId);
    schema.getFields().add(field);
    
    // Logging mixed in
    log.info("Field added");
    
    // Persistence
    saveSchema(schema);
}
```

**EventChains:**
```java
EventChain<FormBuilderContext> chain = EventChain.strict()
    .useMiddleware(new ValidationMiddleware<>())  // Validation
    .useMiddleware(new AuditMiddleware<>())       // Logging
    .addEvent(new ValidateIntentEvent())          // Business logic
    .addEvent(new ApplyIntentEvent())             // Business logic
    .addEvent(new PersistEvent());                // Persistence

chain.execute(context);
```

**Benefits:**
- Clear separation of concerns
- Middleware is reusable across all operations
- Easy to add/remove middleware
- Observable execution flow
- Testable in isolation

## 🤝 Contributing

This is a demonstration project showcasing the EventChains pattern. Feel free to:
- Extend with new field types
- Add more middleware
- Implement undo/redo
- Add real-time collaboration

## 📄 License

MIT License - See LICENSE file for details

## 👤 Author

Created by Jesse Glover (@RPDevJesco)
Demonstrating EventChains pattern for visual builders with two-way JSON/UI sync

## 🔗 Related Projects

- EventChains-CS: C# implementation with Unity AI agents
- EventChains-Python: Python implementation with ML training pipelines
- EventChains-Ruby: Ruby implementation
- EventChain-Performance-Test: C implementation with performance benchmarks

---

**Built with EventChains** - Observable, Composable, Maintainable Sequential Workflows
