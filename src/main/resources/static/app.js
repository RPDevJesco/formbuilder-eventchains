
const API_BASE = 'http://localhost:8080/api/forms';
const FORM_ID = 'demo-form';

class FormBuilder {
    constructor() {
        this.formSchema = null;
        this.currentEditingField = null;
        this.init();
    }

    async init() {
        this.setupEventListeners();
        await this.loadForm();
        this.log('Form Builder initialized', 'success');
    }

    setupEventListeners() {
        document.querySelectorAll('.palette-item').forEach(item => {
            item.addEventListener('dragstart', (e) => this.handlePaletteDragStart(e));
        });

        const canvas = document.getElementById('form-canvas');
        canvas.addEventListener('dragover', (e) => this.handleCanvasDragOver(e));
        canvas.addEventListener('drop', (e) => this.handleCanvasDrop(e));
        canvas.addEventListener('dragleave', (e) => this.handleCanvasDragLeave(e));

        document.getElementById('update-from-json').addEventListener('click', () => this.updateFromJSON());
        document.getElementById('copy-json').addEventListener('click', () => this.copyJSON());

        document.querySelectorAll('.modal-close').forEach(btn => {
            btn.addEventListener('click', () => this.closeModal());
        });
        document.getElementById('save-properties').addEventListener('click', () => this.saveFieldProperties());
        document.getElementById('delete-field').addEventListener('click', () => this.deleteField());
    }

    handlePaletteDragStart(e) {
        const fieldType = e.target.dataset.fieldType;
        e.dataTransfer.setData('fieldType', fieldType);
        e.dataTransfer.effectAllowed = 'copy';
        this.log(`Dragging ${fieldType} field`, 'info');
    }

    handleCanvasDragOver(e) {
        e.preventDefault();
        e.dataTransfer.dropEffect = 'copy';
        document.getElementById('form-canvas').classList.add('drag-over');
    }

    handleCanvasDragLeave(e) {
        if (e.target.id === 'form-canvas') {
            document.getElementById('form-canvas').classList.remove('drag-over');
        }
    }

    async handleCanvasDrop(e) {
        e.preventDefault();
        document.getElementById('form-canvas').classList.remove('drag-over');

        const fieldType = e.dataTransfer.getData('fieldType');
        if (fieldType) {
            await this.addField(fieldType);
        }
    }

    async loadForm() {
        try {
            const response = await fetch(`${API_BASE}/${FORM_ID}`);
            if (response.ok) {
                this.formSchema = await response.json();
            } else {
                const createResponse = await fetch(`${API_BASE}?formId=${FORM_ID}`, {
                    method: 'POST'
                });
                this.formSchema = await createResponse.json();
            }
            this.renderForm();
            this.updateJSONEditor();
            this.log('Form loaded successfully', 'success');
        } catch (error) {
            this.log(`Error loading form: ${error.message}`, 'error');
        }
    }

    async processIntent(intent) {
        try {
            this.log(`Processing intent: ${intent.action}`, 'info');
            const response = await fetch(`${API_BASE}/${FORM_ID}/intent`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(intent)
            });

            if (!response.ok) {
                throw new Error('Failed to process intent');
            }

            this.formSchema = await response.json();
            this.renderForm();
            this.updateJSONEditor();
            this.log(`Intent processed: ${intent.action}`, 'success');
        } catch (error) {
            this.log(`Error processing intent: ${error.message}`, 'error');
        }
    }

    async addField(fieldType) {
        const intent = {
            action: 'add_field',
            fieldType: fieldType,
            label: `New ${fieldType} field`,
            required: false,
            placeholder: `Enter ${fieldType}...`
        };

        if (fieldType === 'select') {
            intent.options = ['Option 1', 'Option 2', 'Option 3'];
        }

        await this.processIntent(intent);
    }

    async editField(fieldId, updates) {
        const intent = {
            action: 'edit_field',
            fieldId: fieldId,
            ...updates
        };
        await this.processIntent(intent);
    }

    async removeField(fieldId) {
        const intent = {
            action: 'remove_field',
            fieldId: fieldId
        };
        await this.processIntent(intent);
    }

    renderForm() {
        const canvas = document.getElementById('form-canvas');
        
        if (!this.formSchema || !this.formSchema.fields || this.formSchema.fields.length === 0) {
            canvas.innerHTML = '<div class="empty-state"><p>Drag fields here to build your form</p></div>';
            return;
        }

        canvas.innerHTML = '';
        this.formSchema.fields.forEach(field => {
            const fieldElement = this.createFieldElement(field);
            canvas.appendChild(fieldElement);
        });
    }

    createFieldElement(field) {
        const div = document.createElement('div');
        div.className = 'field-item';
        div.draggable = true;
        div.dataset.fieldId = field.id;

        div.innerHTML = `
            <div class="field-header">
                <div>
                    <span class="field-label">${field.label}</span>
                    ${field.required ? '<span class="field-required">*</span>' : ''}
                </div>
                <span class="field-type">${field.type}</span>
            </div>
            <div class="field-actions">
                <button onclick="formBuilder.openFieldProperties('${field.id}')">Edit</button>
                <button onclick="formBuilder.removeField('${field.id}')">Remove</button>
            </div>
        `;

        div.addEventListener('dragstart', (e) => {
            e.stopPropagation();
            div.classList.add('dragging');
            e.dataTransfer.setData('fieldId', field.id);
        });

        div.addEventListener('dragend', () => {
            div.classList.remove('dragging');
        });

        return div;
    }

    updateJSONEditor() {
        const editor = document.getElementById('json-editor');
        editor.value = JSON.stringify(this.formSchema, null, 2);
    }

    async updateFromJSON() {
        try {
            const editor = document.getElementById('json-editor');
            const newSchema = JSON.parse(editor.value);
            
            const response = await fetch(`${API_BASE}/${FORM_ID}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(newSchema)
            });

            if (!response.ok) {
                throw new Error('Failed to update schema');
            }

            this.formSchema = await response.json();
            this.renderForm();
            this.log('Form updated from JSON', 'success');
        } catch (error) {
            this.log(`Error updating from JSON: ${error.message}`, 'error');
        }
    }

    copyJSON() {
        const editor = document.getElementById('json-editor');
        editor.select();
        document.execCommand('copy');
        this.log('JSON copied to clipboard', 'success');
    }

    openFieldProperties(fieldId) {
        const field = this.formSchema.fields.find(f => f.id === fieldId);
        if (!field) return;

        this.currentEditingField = fieldId;

        document.getElementById('field-label').value = field.label;
        document.getElementById('field-required').checked = field.required;
        document.getElementById('field-placeholder').value = field.placeholder || '';

        const optionsGroup = document.getElementById('options-group');
        if (field.type === 'select') {
            optionsGroup.style.display = 'block';
            document.getElementById('field-options').value = (field.options || []).join('\n');
        } else {
            optionsGroup.style.display = 'none';
        }

        document.getElementById('properties-modal').classList.add('active');
    }

    closeModal() {
        document.getElementById('properties-modal').classList.remove('active');
        this.currentEditingField = null;
    }

    async saveFieldProperties() {
        if (!this.currentEditingField) return;

        const field = this.formSchema.fields.find(f => f.id === this.currentEditingField);
        const updates = {
            label: document.getElementById('field-label').value,
            required: document.getElementById('field-required').checked,
            placeholder: document.getElementById('field-placeholder').value
        };

        if (field.type === 'select') {
            const optionsText = document.getElementById('field-options').value;
            updates.options = optionsText.split('\n').filter(o => o.trim());
        }

        await this.editField(this.currentEditingField, updates);
        this.closeModal();
    }

    async deleteField() {
        if (!this.currentEditingField) return;
        await this.removeField(this.currentEditingField);
        this.closeModal();
    }

    log(message, type = 'info') {
        const logContent = document.getElementById('activity-log-content');
        const entry = document.createElement('div');
        entry.className = `log-entry ${type}`;
        
        const timestamp = new Date().toLocaleTimeString();
        entry.textContent = `[${timestamp}] ${message}`;
        
        logContent.insertBefore(entry, logContent.firstChild);
        
        while (logContent.children.length > 50) {
            logContent.removeChild(logContent.lastChild);
        }

        console.log(`[${type.toUpperCase()}] ${message}`);
    }
}

let formBuilder;
document.addEventListener('DOMContentLoaded', () => {
    formBuilder = new FormBuilder();
});
