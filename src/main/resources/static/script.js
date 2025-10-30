// Global variables - Version 2.5 (Cache Bust)
console.log('🚀 Script.js Version 2.5 loaded - Cache bust successful!');
let currentEditingId = null;
let currentUserId = null;
let currentOrgId = null;
let organizations = [];
let users = [];
let roles = [];
let groups = [];
let permissions = [];
let gateways = [];
let contents = [];

// Helper functions for group resource management - defined first
window.checkIfGatewayInGroup = async function(groupId, gatewayId) {
    try {
        const result = await groupResourceApiCall(`/gateways/group-resources/group/${groupId}`);
        return result.inGroup.some(gw => gw.id === gatewayId);
    } catch (error) {
        console.error('Error checking if gateway in group:', error);
        return false;
    }
};

window.checkIfContentInGroup = async function(groupId, contentId) {
    try {
        const result = await groupResourceApiCall(`/contents/group-resources/group/${groupId}`);
        return result.inGroup.some(ct => ct.id === contentId);
    } catch (error) {
        console.error('Error checking if content in group:', error);
        return false;
    }
};

// Removed: findOrCreateAllResourceSet - business logic moved to backend

// Removed: findOrCreateSelectedResourceSet - business logic moved to backend

// New function for group-specific SELECTED resource sets
// Removed: findOrCreateGroupSelectedResourceSet - business logic moved to backend

// Removed: addGatewayToGroup - business logic moved to backend

// Removed: removeGatewayFromGroup - business logic moved to backend

// Removed: addContentToGroup - business logic moved to backend

// Removed: removeContentFromGroup - business logic moved to backend

// Old saveGroupResourceManagement function removed - replaced with saveGroupResourcesManagement

// Removed: Complex group resource management logic - moved to backend

// Function to check and update Save button state
window.updateSaveButtonState = function() {
    console.log('updateSaveButtonState called');
    
    // Find the save button more reliably
    const saveButton = document.querySelector('#groupManageResourcesModal button[onclick="saveGroupResourceManagement()"]');
    if (!saveButton) {
        console.log('Save button not found');
        return;
    }
    
    const gatewayPermission = document.getElementById('gatewayPermissionSelect')?.value;
    const contentPermission = document.getElementById('contentPermissionSelect')?.value;
    
    console.log('Permissions:', { gatewayPermission, contentPermission });
    console.log('Gateway permission value:', gatewayPermission);
    console.log('Content permission value:', contentPermission);
    
    // Check if any resources are selected
    const gatewayContainer = document.getElementById('groupManageGatewaysList');
    const contentContainer = document.getElementById('groupManageContentsList');
    
    const hasGatewaySelections = gatewayContainer?.querySelectorAll('input[type="checkbox"]:checked').length > 0;
    const hasContentSelections = contentContainer?.querySelectorAll('input[type="checkbox"]:checked').length > 0;
    
    const hasValidGatewayPermission = gatewayPermission && gatewayPermission !== 'NONE';
    const hasValidContentPermission = contentPermission && contentPermission !== 'NONE';
    
    const shouldEnableSave = (hasGatewaySelections && hasValidGatewayPermission) || 
                           (hasContentSelections && hasValidContentPermission);
    
    if (shouldEnableSave) {
        saveButton.disabled = false;
        saveButton.classList.remove('btn-secondary');
        saveButton.classList.add('btn-primary');
        console.log('Save button enabled');
    } else {
        saveButton.disabled = true;
        saveButton.classList.remove('btn-primary');
        saveButton.classList.add('btn-secondary');
        console.log('Save button disabled');
    }
};

// Temporary debug function - call this from console to manually enable save button
window.debugEnableSaveButton = function() {
    const saveButton = document.querySelector('#groupManageResourcesModal button[onclick="saveGroupResourceManagement()"]');
    if (saveButton) {
        saveButton.disabled = false;
        saveButton.classList.remove('btn-secondary');
        saveButton.classList.add('btn-primary');
        console.log('Save button manually enabled for debugging');
            } else {
        console.log('Save button not found');
    }
};

// Debug function to check current state
window.debugCheckState = function() {
    console.log('=== DEBUG STATE CHECK ===');
    console.log('Gateway all selected state:', window.gatewayAllSelectedState);
    console.log('Content all selected state:', window.contentAllSelectedState);
    console.log('Gateway permission select:', document.getElementById('gatewayPermissionSelect')?.value);
    console.log('Content permission select:', document.getElementById('contentPermissionSelect')?.value);
    
    const gatewayContainer = document.getElementById('groupManageGatewaysList');
    const contentContainer = document.getElementById('groupManageContentsList');
    
    if (gatewayContainer) {
        const gatewayCheckboxes = gatewayContainer.querySelectorAll('input[type="checkbox"]');
        console.log('Gateway checkboxes found:', gatewayCheckboxes.length);
        console.log('Gateway checkboxes checked:', gatewayContainer.querySelectorAll('input[type="checkbox"]:checked').length);
    }
    
    if (contentContainer) {
        const contentCheckboxes = contentContainer.querySelectorAll('input[type="checkbox"]');
        console.log('Content checkboxes found:', contentCheckboxes.length);
        console.log('Content checkboxes checked:', contentContainer.querySelectorAll('input[type="checkbox"]:checked').length);
    }
    
    console.log('=== END DEBUG STATE CHECK ===');
};

// Define functions in global scope immediately
// Remove duplicate complex resource management functions - business logic moved to simplified functions

// Remove second duplicate complex resource management function

// Helper functions for loading resources - also in global scope
window.loadGatewaysForViewModal = async function(groupId) {
    try {
        const orgId = document.getElementById('currentOrgSelect').value;
        if (!orgId) {
            showToast('Please select an organization first', 'warning');
            return;
        }
        
        const data = await apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/gateways/selected`);
        const gateways = data.content || data;
        
        const container = document.getElementById('groupViewGatewaysList');
        if (gateways.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>No gateways assigned to this group</p></div>';
        } else {
            container.innerHTML = gateways.map(gateway => `
                <div class="data-card">
                    <div class="data-card-header">
                        <div class="data-card-title">${gateway.name}</div>
                    </div>
                    <div class="data-card-content">
                        <div class="data-item">
                            <span class="data-label">Description:</span>
                            <span class="data-value">${gateway.description || 'N/A'}</span>
                        </div>
                        <div class="data-item">
                            <span class="data-label">URL:</span>
                            <span class="data-value">${gateway.url}</span>
                        </div>
                    </div>
                </div>
            `).join('');
        }
    } catch (error) {
        console.error('Error loading gateways for view modal:', error);
        document.getElementById('groupViewGatewaysList').innerHTML = '<div class="error-state"><p>Failed to load gateways</p></div>';
    }
};

window.loadContentsForViewModal = async function(groupId) {
    try {
        const orgId = document.getElementById('currentOrgSelect').value;
        if (!orgId) {
            showToast('Please select an organization first', 'warning');
            return;
        }
        
        const data = await apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/contents/selected`);
        const contents = data.content || data;
        
        const container = document.getElementById('groupViewContentsList');
        if (contents.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>No contents assigned to this group</p></div>';
        } else {
            container.innerHTML = contents.map(content => `
                <div class="data-card">
                    <div class="data-card-header">
                        <div class="data-card-title">${content.name}</div>
                    </div>
                    <div class="data-card-content">
                        <div class="data-item">
                            <span class="data-label">Description:</span>
                            <span class="data-value">${content.description || 'N/A'}</span>
                        </div>
                        <div class="data-item">
                            <span class="data-label">Visibility:</span>
                            <span class="data-value">${content.visibility}</span>
                        </div>
                    </div>
                </div>
            `).join('');
        }
    } catch (error) {
        console.error('Error loading contents for view modal:', error);
        document.getElementById('groupViewContentsList').innerHTML = '<div class="error-state"><p>Failed to load contents</p></div>';
    }
};

window.loadGatewaysForManageModal = async function(groupId) {
    try {
        const orgId = document.getElementById('currentOrgSelect').value;
        if (!orgId) {
            showToast('Please select an organization first', 'warning');
        return;
    }
    
        const data = await apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/gateways/non-selected`);
        const gateways = data.content || data;
        
        const container = document.getElementById('groupManageGatewaysList');
        if (gateways.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>All gateways are already assigned to this group</p></div>';
        } else {
            container.innerHTML = gateways.map(gateway => `
                <div class="resource-item">
                    <input type="checkbox" id="gateway-${gateway.id}" value="${gateway.id}" onchange="window.updateSaveButtonState()">
                    <label for="gateway-${gateway.id}">
                        <strong>${gateway.name}</strong>
                        <br><small>${gateway.description || 'No description'}</small>
                    </label>
                </div>
            `).join('');
        }
    } catch (error) {
        console.error('Error loading gateways for manage modal:', error);
        document.getElementById('groupManageGatewaysList').innerHTML = '<div class="error-state"><p>Failed to load gateways</p></div>';
    }
};

window.loadContentsForManageModal = async function(groupId) {
    try {
        const orgId = document.getElementById('currentOrgSelect').value;
        if (!orgId) {
            showToast('Please select an organization first', 'warning');
        return;
    }
    
        const data = await apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/contents/non-selected`);
        const contents = data.content || data;
        
        const container = document.getElementById('groupManageContentsList');
        if (contents.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>All contents are already assigned to this group</p></div>';
            } else {
            container.innerHTML = contents.map(content => `
                <div class="resource-item">
                    <input type="checkbox" id="content-${content.id}" value="${content.id}" onchange="window.updateSaveButtonState()">
                    <label for="content-${content.id}">
                        <strong>${content.name}</strong>
                        <br><small>${content.description || 'No description'}</small>
                    </label>
                </div>
            `).join('');
        }
    } catch (error) {
        console.error('Error loading contents for manage modal:', error);
        document.getElementById('groupManageContentsList').innerHTML = '<div class="error-state"><p>Failed to load contents</p></div>';
    }
};

// Additional helper functions for the manage modal
window.toggleGatewaySelection = function(gatewayId) {
    const checkbox = document.getElementById(`gateway-${gatewayId}`);
    if (checkbox) {
        checkbox.checked = !checkbox.checked;
        window.updateSaveButtonState();
        
        if (checkbox.checked) {
            showToast('Gateway added to selection', 'success');
        }
    }
    
    // Update save button state
    window.updateSaveButtonState();
};

window.toggleContentSelection = function(contentId) {
    const checkbox = document.getElementById(`content-${contentId}`);
    if (checkbox) {
        checkbox.checked = !checkbox.checked;
        window.updateSaveButtonState();
        
        if (checkbox.checked) {
            showToast('Content added to selection', 'success');
        }
    }
    
    // Update save button state
    console.log('Calling updateSaveButtonState from toggleContentSelection');
    window.updateSaveButtonState();
};

window.selectAllGatewaysForGroup = function() {
    console.log('selectAllGatewaysForGroup called');
    
    const gatewayCheckboxes = document.querySelectorAll('#groupManageGatewaysList input[type="checkbox"]');
    gatewayCheckboxes.forEach(checkbox => {
        checkbox.checked = true;
    });
    
    showToast('All gateways selected - click Save to apply changes', 'success');
    
    // Update save button state
    console.log('Calling updateSaveButtonState from selectAllGatewaysForGroup');
    window.updateSaveButtonState();
};

window.selectAllContentsForGroup = function() {
    console.log('selectAllContentsForGroup called');
    
    const contentCheckboxes = document.querySelectorAll('#groupManageContentsList input[type="checkbox"]');
    contentCheckboxes.forEach(checkbox => {
        checkbox.checked = true;
    });
    
    showToast('All contents selected - click Save to apply changes', 'success');
    
    // Update save button state
    console.log('Calling updateSaveButtonState from selectAllContentsForGroup');
    window.updateSaveButtonState();
};

window.switchTab = function(tabId) {
    // Hide all tab contents
    const tabContents = document.querySelectorAll('.tab-content');
    tabContents.forEach(content => {
        content.classList.remove('active');
    });
    
    // Remove active class from all tab buttons
    const tabButtons = document.querySelectorAll('.tab-button');
    tabButtons.forEach(button => {
        button.classList.remove('active');
    });
    
    // Show selected tab content
    const selectedTab = document.getElementById(tabId);
    if (selectedTab) {
        selectedTab.classList.add('active');
    }
    
    // Add active class to clicked button
    const clickedButton = document.querySelector(`[onclick="switchTab('${tabId}')"]`);
    if (clickedButton) {
        clickedButton.classList.add('active');
    }
};

window.switchManageTab = function(tabId) {
    // Hide all tab contents
    const tabContents = document.querySelectorAll('.tab-content');
    tabContents.forEach(content => {
        content.classList.remove('active');
    });
    
    // Remove active class from all tab buttons
    const tabButtons = document.querySelectorAll('.tab-button');
    tabButtons.forEach(button => {
        button.classList.remove('active');
    });
    
    // Show selected tab content
    const selectedTab = document.getElementById(tabId);
    if (selectedTab) {
        selectedTab.classList.add('active');
    }
    
    // Add active class to clicked button
    const clickedButton = document.querySelector(`[onclick="switchManageTab('${tabId}')"]`);
    if (clickedButton) {
        clickedButton.classList.add('active');
    }
};

// API Base URL
const API_BASE_URL = 'http://localhost:8080';

// API Helper Functions
async function apiCall(endpoint, options = {}) {
    const url = endpoint.startsWith('http') ? endpoint : `${API_BASE_URL}${endpoint}`;
    
    const config = {
        method: 'GET',
        headers: {
            'Content-Type': 'application/json',
        },
        ...options
    };
    
    // Add user ID header if available
    if (currentUserId) {
        config.headers['X-User-ID'] = currentUserId;
    }
    
    // Add organization header if available
    if (currentOrgId) {
        config.headers['X-Org-ID'] = currentOrgId;
    }
    
    try {
        const response = await fetch(url, config);
        
        if (!response.ok) {
            let errorMessage = `HTTP error! status: ${response.status}`;
            try {
                const errorData = await response.json();
                if (errorData.message) {
                    errorMessage = errorData.message;
                } else if (errorData.error) {
                    errorMessage = errorData.error;
                }
            } catch (e) {
                // If response is not JSON, use the status text
                errorMessage = response.statusText || errorMessage;
            }
            throw new Error(errorMessage);
        }
        
        const contentType = response.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
            return await response.json();
                    } else {
            return await response.text();
        }
    } catch (error) {
        console.error('API call failed:', error);
        throw error;
    }
}

// Toast notification
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    if (!toast) return;
    
    toast.textContent = message;
    toast.className = `toast ${type}`;
    toast.style.display = 'block';
    
    setTimeout(() => {
        toast.style.display = 'none';
    }, 3000);
}

// Modal functions
function showModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'block';
    }
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'none';
    }
}


async function loadUsersByOrg(orgId) {
    try {
        const data = await apiCall(`/api/orgs/${orgId}/users`);
        users = data.content || data;
        await displayUsers(users);
    } catch (error) {
        console.error('Error loading users:', error);
        const errorMessage = error.message || 'Failed to load users';
        showToast(errorMessage, 'error');
    }
}

function displayUsers(userList) {
    const container = document.getElementById('usersList');
    if (!container) return;
    
    container.innerHTML = userList.map(user => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${user.username}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editUser('${user.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteUser('${user.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Email:</span>
                    <span class="data-value">${user.email}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${user.firstName} ${user.lastName}</span>
                </div>
            </div>
        </div>
    `).join('');
}



// Load functions for different sections
function loadGroups() {
    const orgId = document.getElementById('currentOrgSelect').value;
    if (orgId) {
        loadGroupsByOrg(orgId);
    } else {
        showToast('Please select an organization first', 'warning');
    }
}

// Role Functions
async function loadRoles() {
    if (currentOrgId) {
        loadRolesByOrg(currentOrgId);
    } else {
        showToast('Please select an organization first', 'warning');
    }
}

// Permission Functions - removed duplicate

// loadGatewaysByOrg function removed - using the main one with correct path

async function displayGateways(gatewayList) {
    const container = document.getElementById('gatewaysList');
    if (!container) return;
    
    container.innerHTML = gatewayList.map(gateway => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${gateway.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editGateway('${gateway.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteGateway('${gateway.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${gateway.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${gateway.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">URL:</span>
                    <span class="data-value">${gateway.url}</span>
                </div>
            </div>
        </div>
    `).join('');
}

// loadContentsByOrg function removed - using the main one with correct path

async function displayContents(contentList) {
    const container = document.getElementById('contentsList');
    if (!container) return;
    
    container.innerHTML = contentList.map(content => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${content.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editContent('${content.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteContent('${content.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${content.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${content.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Visibility:</span>
                    <span class="data-value">${content.visibility}</span>
                </div>
            </div>
        </div>
    `).join('');
}

function loadGateways() {
    const orgId = document.getElementById('currentOrgSelect').value;
    if (!orgId) {
        showToast('Please select an organization first', 'warning');
        return;
    }
    if (!currentUserId) {
        showToast('Please select a user first', 'warning');
        return;
    }
    loadGatewaysByOrg(orgId);
}

function loadContents() {
    const orgId = document.getElementById('currentOrgSelect').value;
    if (!orgId) {
        showToast('Please select an organization first', 'warning');
        return;
    }
    if (!currentUserId) {
        showToast('Please select a user first', 'warning');
        return;
    }
    loadContentsByOrg(orgId);
}


// Load users for current user selector (loads all users from portal endpoint)
async function loadUsersForCurrentUserSelect() {
    try {
        const data = await apiCall('/api/portal/users');
        users = data.content || data;
        
        // Populate user selector
        const userSelect = document.getElementById('currentUserSelect');
        if (userSelect) {
            userSelect.innerHTML = '<option value="">Select User</option>';
            users.forEach(user => {
                userSelect.innerHTML += `<option value="${user.id}">${user.firstName} ${user.lastName} (${user.username})</option>`;
            });
            
            // Add change event listener
            userSelect.addEventListener('change', function() {
                currentUserId = this.value;
                console.log('Current user changed to:', currentUserId);
                
                // Reset organization selection when user changes to avoid "user not member of org" errors
                currentOrgId = null;
                const orgSelect = document.getElementById('currentOrgSelect');
                if (orgSelect) {
                    orgSelect.value = '';
                }
                
                // Clear any existing content since organization selection is reset
                clearAllContentSections();
                
                // Get the current active section
                const activeSection = document.querySelector('.content-section.active');
                const sectionId = activeSection ? activeSection.id : 'organisations';
                
                if (sectionId === 'organisations') {
                    // Load organizations directly for the Organizations page
                    if (currentUserId) {
                        loadOrganizations();
                    }
                    // Update content visibility (only requires user selection for organizations page)
                    toggleContentVisibility(sectionId, currentUserId);
                } else if (sectionId === 'settings') {
                    // For settings page, only require user selection
                    if (currentUserId) {
                        loadUsersForAdminSelect();
                        loadAdminUsersList();
                    }
                    // Update content visibility (only requires user selection for settings page)
                    toggleContentVisibility(sectionId, currentUserId);
                } else {
                    // For other pages, load organizations for the selected user (for dropdown)
                    if (currentUserId) {
                        // Add a small delay to ensure currentUserId is properly set
                        setTimeout(() => {
                            loadOrganizationsForCurrentOrgSelect();
                        }, 100);
                    }
                    
                    // Update content visibility - now requires both user and org selection
                    toggleContentVisibility(sectionId, currentOrgId && currentUserId);
                }
                
                updateSelectorWarningStates();
            });
            
            // Set initial warning state
            if (!currentUserId) {
                userSelect.classList.add('warning');
            }
        }
    } catch (error) {
        console.error('Error loading users:', error);
        const errorMessage = error.message || 'Failed to load users';
        showToast(errorMessage, 'error');
    }
}

// User Compact Functions
async function loadUsersForCompactSelect() {
    try {
        const data = await apiCall('/api/portal/users');
        users = data.content || data;
        
        // Populate user selector
        const userSelect = document.getElementById('userSelect');
        if (userSelect) {
            userSelect.innerHTML = '<option value="">Select User</option>';
            users.forEach(user => {
                userSelect.innerHTML += `<option value="${user.id}">${user.username}</option>`;
            });
        }
    } catch (error) {
        console.error('Error loading users:', error);
        const errorMessage = error.message || 'Failed to load users';
        showToast(errorMessage, 'error');
    }
}

// Settings Functions
async function loadUsersForAdminSelect() {
    try {
        const data = await apiCall('/api/portal/users');
        users = data.content || data;
        
        // Populate user selector
        const userSelect = document.getElementById('adminUserSelect');
        if (userSelect) {
            userSelect.innerHTML = '<option value="">Select User</option>';
            users.forEach(user => {
                userSelect.innerHTML += `<option value="${user.id}">${user.username}</option>`;
            });
        }
    } catch (error) {
        console.error('Error loading users:', error);
        const errorMessage = error.message || 'Failed to load users';
        showToast(errorMessage, 'error');
    }
}

// Helper function to populate organization selects with all organizations
// loadOrganizationsForSelect function removed - using top org selector



async function loadUsersByOrg(orgId) {
    try {
        const data = await apiCall(`/api/orgs/${orgId}/users`);
        users = data.content || data;
        await displayUsers(users);
    } catch (error) {
        console.error('Error loading users:', error);
        const errorMessage = error.message || 'Failed to load users';
        showToast(errorMessage, 'error');
    }
}

async function displayUsersWithOrganizations(userList) {
    const container = document.getElementById('usersList');
    if (!container) return;
    
    container.innerHTML = userList.map(user => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${user.username}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editUser('${user.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteUser('${user.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Email:</span>
                    <span class="data-value">${user.email}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${user.firstName} ${user.lastName}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Organization ID:</span>
                    <span class="data-value">${user.orgId || 'N/A'}</span>
                </div>
            </div>
        </div>
    `).join('');
}




async function displayGateways(gatewayList) {
    const container = document.getElementById('gatewaysList');
    if (!container) return;
    
    container.innerHTML = gatewayList.map(gateway => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${gateway.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editGateway('${gateway.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteGateway('${gateway.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${gateway.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${gateway.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">URL:</span>
                    <span class="data-value">${gateway.url}</span>
                </div>
            </div>
        </div>
    `).join('');
}

async function displayContents(contentList) {
    const container = document.getElementById('contentsList');
    if (!container) return;
    
    container.innerHTML = contentList.map(content => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${content.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editContent('${content.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteContent('${content.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${content.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${content.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Visibility:</span>
                    <span class="data-value">${content.visibility}</span>
                </div>
            </div>
        </div>
    `).join('');
}

// Duplicate functions removed - using main ones with correct API paths

// Permission Functions - removed duplicate


async function displayGateways(gatewayList) {
    const container = document.getElementById('gatewaysList');
    if (!container) return;
    
    container.innerHTML = gatewayList.map(gateway => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${gateway.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editGateway('${gateway.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteGateway('${gateway.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${gateway.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${gateway.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">URL:</span>
                    <span class="data-value">${gateway.url}</span>
                </div>
            </div>
        </div>
    `).join('');
}

async function displayContents(contentList) {
    const container = document.getElementById('contentsList');
    if (!container) return;
    
    container.innerHTML = contentList.map(content => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${content.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editContent('${content.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteContent('${content.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${content.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${content.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Visibility:</span>
                    <span class="data-value">${content.visibility}</span>
                </div>
            </div>
        </div>
    `).join('');
}

// Duplicate loadGatewaysByOrg function removed

// Duplicate loadContentsByOrg function removed


async function loadRolesByOrg(orgId) {
// Permission Functions - removed duplicate


async function displayGateways(gatewayList) {
    const container = document.getElementById('gatewaysList');
    if (!container) return;
    
    container.innerHTML = gatewayList.map(gateway => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${gateway.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editGateway('${gateway.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteGateway('${gateway.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${gateway.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${gateway.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">URL:</span>
                    <span class="data-value">${gateway.url}</span>
                </div>
            </div>
        </div>
    `).join('');
}

async function displayContents(contentList) {
    const container = document.getElementById('contentsList');
    if (!container) return;
    
    container.innerHTML = contentList.map(content => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${content.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editContent('${content.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteContent('${content.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${content.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${content.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Visibility:</span>
                    <span class="data-value">${content.visibility}</span>
                </div>
            </div>
        </div>
    `).join('');
}

// Duplicate loadGatewaysByOrg function removed

// Duplicate loadContentsByOrg function removed


async function loadRolesByOrg(orgId) {
    try {
        const data = await apiCall(`/api/orgs/${orgId}/roles`);
        roles = data.content || data;
        await displayRoles(roles);
    } catch (error) {
        const errorMessage = error.message || 'Failed to load roles';
        showToast(errorMessage, 'error');
    }
}

}

// Remove orphaned complex business logic code

// Temporary debug function - call this from console to manually enable save button
window.debugEnableSaveButton = function() {
    const saveButton = document.querySelector('#groupManageResourcesModal button[onclick="saveGroupResourceManagement()"]');
    if (saveButton) {
        saveButton.disabled = false;
        saveButton.classList.remove('btn-secondary');
        saveButton.classList.add('btn-primary');
        console.log('Save button manually enabled for debugging');
    } else {
        console.log('Save button not found');
    }
};

// Debug function to check current state
window.debugCheckState = function() {
    console.log('=== DEBUG STATE CHECK ===');
    
    const gatewayPermission = document.getElementById('gatewayPermissionSelect')?.value;
    const contentPermission = document.getElementById('contentPermissionSelect')?.value;
    
    console.log('Gateway permission:', gatewayPermission);
    console.log('Content permission:', contentPermission);
    
    const gatewayContainer = document.getElementById('groupManageGatewaysList');
    const contentContainer = document.getElementById('groupManageContentsList');
    
    console.log('Gateway container exists:', !!gatewayContainer);
    console.log('Content container exists:', !!contentContainer);
    
    if (gatewayContainer) {
        const sections = gatewayContainer.querySelectorAll('.resource-section');
        console.log('Gateway sections:', sections.length);
        sections.forEach((section, index) => {
            const items = section.querySelectorAll('.resource-item');
            console.log(`Gateway section ${index}:`, items.length, 'items');
        });
    }
    
    if (contentContainer) {
        const sections = contentContainer.querySelectorAll('.resource-section');
        console.log('Content sections:', sections.length);
        sections.forEach((section, index) => {
            const items = section.querySelectorAll('.resource-item');
            console.log(`Content section ${index}:`, items.length, 'items');
        });
    }
    
    console.log('Gateway all selected:', window.gatewayAllSelectedState);
    console.log('Content all selected:', window.contentAllSelectedState);
    
    const saveButton = document.querySelector('#groupManageResourcesModal button[onclick="saveGroupResourceManagement()"]');
    console.log('Save button found:', !!saveButton);
    if (saveButton) {
        console.log('Save button disabled:', saveButton.disabled);
        console.log('Save button classes:', saveButton.className);
    }
    
    console.log('=== END DEBUG STATE CHECK ===');
};

// Remove fourth set of duplicate complex resource management functions

window.showGroupManageResourcesModalFull = async function(groupId, groupName) {
    console.log('showGroupManageResourcesModalFull called with:', { groupId, groupName });
    try {
        // Load group details
        const groupDetails = await apiCall(`/groups/${groupId}`);
        console.log('Group details loaded:', groupDetails);
        
        // Set group info
        document.getElementById('groupManageResourcesGroupId').value = groupId;
        document.getElementById('groupManageResourcesGroupName').value = groupName;
        
        // Load existing permissions into dropdowns
        const gatewayPermSelect = document.getElementById('gatewayPermissionSelect');
        const contentPermSelect = document.getElementById('contentPermissionSelect');
        
        // Find existing permissions from group's resource accesses
        const existingGatewayAccess = groupDetails.resourceAccesses?.find(ra => {
            return ra.resourceType === 'GATEWAY';
        });
        
        const existingContentAccess = groupDetails.resourceAccesses?.find(ra => {
            return ra.resourceType === 'DIGITAL_CONTENT';
        });
        
        console.log('Existing gateway access:', existingGatewayAccess);
        console.log('Existing content access:', existingContentAccess);
        
        if (gatewayPermSelect) {
            if (existingGatewayAccess) {
                gatewayPermSelect.value = existingGatewayAccess.permissionLevel;
                console.log('Set gateway permission dropdown to existing value:', existingGatewayAccess.permissionLevel);
            } else {
                gatewayPermSelect.value = 'NONE';
                console.log('Reset gateway permission dropdown to NONE');
            }
        }
        
        if (contentPermSelect) {
            if (existingContentAccess) {
                contentPermSelect.value = existingContentAccess.permissionLevel;
                console.log('Set content permission dropdown to existing value:', existingContentAccess.permissionLevel);
            } else {
                contentPermSelect.value = 'NONE';
                console.log('Reset content permission dropdown to NONE');
            }
        }
        
        // Reset selections
        currentGroupResourceSelections = { 
            gateways: { ids: new Set(), permission: 'NONE', useAll: false },
            contents: { ids: new Set(), permission: 'NONE', useAll: false }
        };
        
        // Clear any previous "Select All" states
        window.gatewayAllSelectedState = null;
        window.contentAllSelectedState = null;
        
        // Note: Permission dropdowns are already set above based on existing permissions
        
        // Load gateways and contents for the group
        console.log('Loading resources for groupId:', groupId);
        await Promise.all([
            window.loadGatewaysForManageModal(groupId),
            window.loadContentsForManageModal(groupId)
        ]);
        
        showModal('groupManageResourcesModal');
        
        // Add event listeners for permission dropdowns
        const gatewaySelect = document.getElementById('gatewayPermissionSelect');
        const contentSelect = document.getElementById('contentPermissionSelect');
        
        if (gatewaySelect) {
            gatewaySelect.addEventListener('change', function() {
                console.log('Gateway permission changed to:', this.value);
                window.updateSaveButtonState();
            });
        }
        
        if (contentSelect) {
            contentSelect.addEventListener('change', function() {
                console.log('Content permission changed to:', this.value);
                window.updateSaveButtonState();
            });
        }
        
        // Initial save button state
        window.updateSaveButtonState();
    } catch (error) {
        console.error('Error in showGroupManageResourcesModal:', error);
        const errorMessage = error.message || 'Failed to load group resources';
        showToast(errorMessage, 'error');
    }
};

// Helper functions for loading resources - also in global scope
window.loadGatewaysForViewModal = async function(groupId) {
    console.log('loadGatewaysForViewModal called with groupId:', groupId);
    try {
        console.log('Making API call to:', `/gateways/group-resources/group/${groupId}`);
        const result = await groupResourceApiCall(`/gateways/group-resources/group/${groupId}`);
        const gateways = result.inGroup || [];
        console.log('Gateways loaded:', gateways);
        const container = document.getElementById('groupViewGatewaysList');
        
        if (!gateways || gateways.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>No gateways found for this group</p></div>';
            return;
        }
        
        container.innerHTML = gateways.map(gateway => `
            <div class="data-card">
                <div class="data-card-header">
                    <div class="data-card-title">${gateway.name}</div>
                </div>
                <div class="data-card-content">
                    <div class="data-item">
                        <span class="data-label">ID:</span>
                        <span class="data-value">${gateway.id}</span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">Description:</span>
                        <span class="data-value">${gateway.description || 'N/A'}</span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">Status:</span>
                        <span class="data-value">${gateway.status || 'N/A'}</span>
                    </div>
                </div>
            </div>
        `).join('');
    } catch (error) {
        console.error('Error loading gateways for view:', error);
        document.getElementById('groupViewGatewaysList').innerHTML = '<div class="error-state"><p>Failed to load gateways</p></div>';
    }
};

window.loadContentsForViewModal = async function(groupId) {
    console.log('loadContentsForViewModal called with groupId:', groupId);
    try {
        console.log('Making API call to:', `/contents/group-resources/group/${groupId}`);
        const result = await groupResourceApiCall(`/contents/group-resources/group/${groupId}`);
        const contents = result.inGroup || [];
        console.log('Contents loaded:', contents);
        const container = document.getElementById('groupViewContentsList');
        
        if (!contents || contents.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>No contents found for this group</p></div>';
            return;
        }
        
        container.innerHTML = contents.map(content => `
            <div class="data-card">
                <div class="data-card-header">
                    <div class="data-card-title">${content.name}</div>
                </div>
                <div class="data-card-content">
                    <div class="data-item">
                        <span class="data-label">ID:</span>
                        <span class="data-value">${content.id}</span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">Description:</span>
                        <span class="data-value">${content.description || 'N/A'}</span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">Type:</span>
                        <span class="data-value">${content.type || 'N/A'}</span>
                    </div>
                </div>
            </div>
        `).join('');
    } catch (error) {
        console.error('Error loading contents for view:', error);
        document.getElementById('groupViewContentsList').innerHTML = '<div class="error-state"><p>Failed to load contents</p></div>';
    }
};

window.loadGatewaysForManageModal = async function(groupId) {
    console.log('loadGatewaysForManageModal called with groupId:', groupId);
    try {
        const result = await groupResourceApiCall(`/gateways/group-resources/group/${groupId}`);
        const container = document.getElementById('groupManageGatewaysList');
        
        const gatewaysInGroup = result.inGroup || [];
        const gatewaysNotInGroup = result.notInGroup || [];
        
        if (gatewaysInGroup.length === 0 && gatewaysNotInGroup.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>No gateways found for this organization</p></div>';
            return;
        }
        
        container.innerHTML = `
            <div class="resource-selection-container">
                <div class="resource-section">
                    <h4>Available Gateways</h4>
                    <div class="resource-list">
                        ${gatewaysNotInGroup.map(gateway => `
                            <div class="resource-item" onclick="toggleGatewaySelection('${gateway.id}')">
                                <div class="resource-info">
                                    <strong>${gateway.name}</strong>
                                    <small>${gateway.description || 'No description'}</small>
                                </div>
                                <button class="btn btn-sm btn-primary" onclick="event.stopPropagation(); toggleGatewaySelection('${gateway.id}')">
                                    <i class="fas fa-plus"></i> Add
                                </button>
                            </div>
                        `).join('')}
                    </div>
                </div>
                <div class="resource-section">
                    <h4>Selected Gateways</h4>
                    <div class="resource-list">
                        ${gatewaysInGroup.map(gateway => `
                            <div class="resource-item selected">
                                <div class="resource-info">
                                    <strong>${gateway.name}</strong>
                                    <small>${gateway.description || 'No description'}</small>
                                </div>
                                <button class="btn btn-sm btn-danger" onclick="toggleGatewaySelection('${gateway.id}')">
                                    <i class="fas fa-minus"></i> Remove
                                </button>
                            </div>
                        `).join('')}
                    </div>
                </div>
            </div>
        `;
    } catch (error) {
        console.error('Error loading gateways for management:', error);
        document.getElementById('groupManageGatewaysList').innerHTML = '<div class="error-state"><p>Failed to load gateways</p></div>';
    }
};

window.loadContentsForManageModal = async function(groupId) {
    console.log('loadContentsForManageModal called with groupId:', groupId);
    try {
        const result = await groupResourceApiCall(`/contents/group-resources/group/${groupId}`);
        const container = document.getElementById('groupManageContentsList');
        
        const contentsInGroup = result.inGroup || [];
        const contentsNotInGroup = result.notInGroup || [];
        
        if (contentsInGroup.length === 0 && contentsNotInGroup.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>No contents found for this organization</p></div>';
            return;
        }
        
        container.innerHTML = `
            <div class="resource-selection-container">
                <div class="resource-section">
                    <h4>Available Contents</h4>
                    <div class="resource-list">
                        ${contentsNotInGroup.map(content => `
                            <div class="resource-item" onclick="toggleContentSelection('${content.id}')">
                                <div class="resource-info">
                                    <strong>${content.name}</strong>
                                    <small>${content.description || 'No description'}</small>
                                </div>
                                <button class="btn btn-sm btn-primary" onclick="event.stopPropagation(); toggleContentSelection('${content.id}')">
                                    <i class="fas fa-plus"></i> Add
                                </button>
                            </div>
                        `).join('')}
                    </div>
                </div>
                <div class="resource-section">
                    <h4>Selected Contents</h4>
                    <div class="resource-list">
                        ${contentsInGroup.map(content => `
                            <div class="resource-item selected">
                                <div class="resource-info">
                                    <strong>${content.name}</strong>
                                    <small>${content.description || 'No description'}</small>
                                </div>
                                <button class="btn btn-sm btn-danger" onclick="toggleContentSelection('${content.id}')">
                                    <i class="fas fa-minus"></i> Remove
                                </button>
                            </div>
                        `).join('')}
                    </div>
                </div>
            </div>
        `;
    } catch (error) {
        console.error('Error loading contents for management:', error);
        document.getElementById('groupManageContentsList').innerHTML = '<div class="error-state"><p>Failed to load contents</p></div>';
    }
};

// Additional helper functions for the manage modal
window.toggleGatewaySelection = function(gatewayId) {
    console.log('toggleGatewaySelection called with gatewayId:', gatewayId);
    
    // Get current group ID
    const groupId = document.getElementById('groupManageResourcesGroupId').value;
    if (!groupId) {
        console.error('No group ID found');
        return;
    }
    
    // Find the gateway element in the current display
    const container = document.getElementById('groupManageGatewaysList');
    if (!container) {
        console.error('Container groupManageGatewaysList not found');
        return;
    }
    
    const availableSection = container.querySelector('.resource-section:first-child .resource-list');
    const selectedSection = container.querySelector('.resource-section:last-child .resource-list');
    
    if (!availableSection || !selectedSection) {
        console.error('Available or selected section not found');
        return;
    }
    
    // Find the gateway element in selected list
    // Selected items don't have onclick on the main div, so we need to look for the button
    let selectedGatewayElement = selectedSection.querySelector(`[onclick*="${gatewayId}"]`);
    if (!selectedGatewayElement) {
        // If not found by onclick, try to find by button onclick
        const selectedButton = selectedSection.querySelector(`button[onclick*="${gatewayId}"]`);
        if (selectedButton) {
            selectedGatewayElement = selectedButton.closest('.resource-item');
        }
    }
    
    // Ensure we have the resource-item container, not the button
    if (selectedGatewayElement && selectedGatewayElement.classList.contains('btn')) {
        selectedGatewayElement = selectedGatewayElement.closest('.resource-item');
    }
    
    if (selectedGatewayElement) {
        console.log('Found selected gateway element:', selectedGatewayElement);
        console.log('Element class list:', selectedGatewayElement.classList.toString());
        console.log('Element tag name:', selectedGatewayElement.tagName);
        
        // Gateway is in selected list, move it to available
        const nameElement = selectedGatewayElement.querySelector('strong');
        const descriptionElement = selectedGatewayElement.querySelector('small');
        
        console.log('Name element:', nameElement);
        console.log('Description element:', descriptionElement);
        
        if (!nameElement || !descriptionElement) {
            console.error('Could not find name or description elements in selected gateway');
            console.log('Selected gateway element HTML:', selectedGatewayElement.innerHTML);
            return;
        }
        
        const gatewayName = nameElement.textContent;
        const gatewayDescription = descriptionElement.textContent;
        
        // Create available gateway element
        const availableElement = document.createElement('div');
        availableElement.className = 'resource-item';
        availableElement.setAttribute('onclick', `toggleGatewaySelection('${gatewayId}')`);
        availableElement.innerHTML = `
            <div class="resource-info">
                <strong>${gatewayName}</strong>
                <small>${gatewayDescription}</small>
            </div>
            <button class="btn btn-sm btn-primary" onclick="event.stopPropagation(); toggleGatewaySelection('${gatewayId}')">
                <i class="fas fa-plus"></i> Add
            </button>
        `;
        
        availableSection.appendChild(availableElement);
        selectedGatewayElement.remove();
        showToast('Gateway removed from selection', 'success');
    } else {
        // Gateway is in available list, move it to selected
        const availableGatewayElement = availableSection.querySelector(`[onclick*="${gatewayId}"]`);
        if (availableGatewayElement) {
            const nameElement = availableGatewayElement.querySelector('strong');
            const descriptionElement = availableGatewayElement.querySelector('small');
            
            if (!nameElement || !descriptionElement) {
                console.error('Could not find name or description elements in available gateway');
                return;
            }
            
            const gatewayName = nameElement.textContent;
            const gatewayDescription = descriptionElement.textContent;
            
            // Create selected gateway element
            const selectedElement = document.createElement('div');
            selectedElement.className = 'resource-item selected';
            selectedElement.setAttribute('onclick', `toggleGatewaySelection('${gatewayId}')`);
            selectedElement.innerHTML = `
                <div class="resource-info">
                    <strong>${gatewayName}</strong>
                    <small>${gatewayDescription}</small>
                </div>
                <button class="btn btn-sm btn-danger" onclick="event.stopPropagation(); toggleGatewaySelection('${gatewayId}')">
                    <i class="fas fa-minus"></i> Remove
                </button>
            `;
            
            selectedSection.appendChild(selectedElement);
            availableGatewayElement.remove();
            showToast('Gateway added to selection', 'success');
        }
    }
    
    // Update save button state
    window.updateSaveButtonState();
};

window.toggleContentSelection = function(contentId) {
    console.log('toggleContentSelection called with contentId:', contentId);
    
    // Get current group ID
    const groupId = document.getElementById('groupManageResourcesGroupId').value;
    if (!groupId) {
        console.error('No group ID found');
        return;
    }
    
    // Find the content element in the current display
    const container = document.getElementById('groupManageContentsList');
    if (!container) {
        console.error('Container groupManageContentsList not found');
        return;
    }
    
    const availableSection = container.querySelector('.resource-section:first-child .resource-list');
    const selectedSection = container.querySelector('.resource-section:last-child .resource-list');
    
    if (!availableSection || !selectedSection) {
        console.error('Available or selected section not found');
        return;
    }
    
    // Find the content element in selected list
    // Selected items don't have onclick on the main div, so we need to look for the button
    let selectedContentElement = selectedSection.querySelector(`[onclick*="${contentId}"]`);
    if (!selectedContentElement) {
        // If not found by onclick, try to find by button onclick
        const selectedButton = selectedSection.querySelector(`button[onclick*="${contentId}"]`);
        if (selectedButton) {
            selectedContentElement = selectedButton.closest('.resource-item');
        }
    }
    
    // Ensure we have the resource-item container, not the button
    if (selectedContentElement && selectedContentElement.classList.contains('btn')) {
        selectedContentElement = selectedContentElement.closest('.resource-item');
    }
    
    if (selectedContentElement) {
        console.log('Found selected content element:', selectedContentElement);
        console.log('Element class list:', selectedContentElement.classList.toString());
        console.log('Element tag name:', selectedContentElement.tagName);
        
        // Content is in selected list, move it to available
        const nameElement = selectedContentElement.querySelector('strong');
        const descriptionElement = selectedContentElement.querySelector('small');
        
        console.log('Name element:', nameElement);
        console.log('Description element:', descriptionElement);
        
        if (!nameElement || !descriptionElement) {
            console.error('Could not find name or description elements in selected content');
            console.log('Selected content element HTML:', selectedContentElement.innerHTML);
            return;
        }
        
        const contentName = nameElement.textContent;
        const contentDescription = descriptionElement.textContent;
        
        // Create available content element
        const availableElement = document.createElement('div');
        availableElement.className = 'resource-item';
        availableElement.setAttribute('onclick', `toggleContentSelection('${contentId}')`);
        availableElement.innerHTML = `
            <div class="resource-info">
                <strong>${contentName}</strong>
                <small>${contentDescription}</small>
            </div>
            <button class="btn btn-sm btn-primary" onclick="event.stopPropagation(); toggleContentSelection('${contentId}')">
                <i class="fas fa-plus"></i> Add
            </button>
        `;
        
        availableSection.appendChild(availableElement);
        selectedContentElement.remove();
        showToast('Content removed from selection', 'success');
    } else {
        // Content is in available list, move it to selected
        const availableContentElement = availableSection.querySelector(`[onclick*="${contentId}"]`);
        if (availableContentElement) {
            const nameElement = availableContentElement.querySelector('strong');
            const descriptionElement = availableContentElement.querySelector('small');
            
            if (!nameElement || !descriptionElement) {
                console.error('Could not find name or description elements in available content');
                return;
            }
            
            const contentName = nameElement.textContent;
            const contentDescription = descriptionElement.textContent;
            
            // Create selected content element
            const selectedElement = document.createElement('div');
            selectedElement.className = 'resource-item selected';
            selectedElement.setAttribute('onclick', `toggleContentSelection('${contentId}')`);
            selectedElement.innerHTML = `
                <div class="resource-info">
                    <strong>${contentName}</strong>
                    <small>${contentDescription}</small>
                </div>
                <button class="btn btn-sm btn-danger" onclick="event.stopPropagation(); toggleContentSelection('${contentId}')">
                    <i class="fas fa-minus"></i> Remove
                </button>
            `;
            
            selectedSection.appendChild(selectedElement);
            availableContentElement.remove();
            showToast('Content added to selection', 'success');
        }
    }
    
    // Update save button state
    console.log('Calling updateSaveButtonState from toggleContentSelection');
    window.updateSaveButtonState();
};

window.selectAllGatewaysForGroup = function() {
    console.log('selectAllGatewaysForGroup called');
    
    const groupId = document.getElementById('groupManageResourcesGroupId').value;
    const permissionLevel = document.getElementById('gatewayPermissionSelect').value;
    
    if (!groupId) {
        showToast('No group selected', 'error');
        return;
    }
    
    if (!permissionLevel || permissionLevel === 'NONE') {
        showToast('Please select a permission level', 'error');
        return;
    }
    
    // Just disable the resource selection UI - backend changes will happen on Save
    document.getElementById('gatewayResourceSelection').style.display = 'none';
    document.getElementById('gatewayAllSelected').style.display = 'block';
    
    // Store the selection state for later use when Save is clicked
    window.gatewayAllSelectedState = {
        groupId: groupId,
        permissionLevel: permissionLevel
    };
    
    showToast('All gateways selected - click Save to apply changes', 'success');
    
    // Update save button state
    console.log('Calling updateSaveButtonState from selectAllGatewaysForGroup');
    window.updateSaveButtonState();
};

window.selectAllContentsForGroup = function() {
    console.log('selectAllContentsForGroup called');
    
    const groupId = document.getElementById('groupManageResourcesGroupId').value;
    const permissionLevel = document.getElementById('contentPermissionSelect').value;
    
    if (!groupId) {
        showToast('No group selected', 'error');
        return;
    }
    
    if (!permissionLevel || permissionLevel === 'NONE') {
        showToast('Please select a permission level', 'error');
        return;
    }
    
    // Just disable the resource selection UI - backend changes will happen on Save
    document.getElementById('contentResourceSelection').style.display = 'none';
    document.getElementById('contentAllSelected').style.display = 'block';
    
    // Store the selection state for later use when Save is clicked
    window.contentAllSelectedState = {
        groupId: groupId,
        permissionLevel: permissionLevel
    };
    
    showToast('All contents selected - click Save to apply changes', 'success');
    
    // Update save button state
    console.log('Calling updateSaveButtonState from selectAllContentsForGroup');
    window.updateSaveButtonState();
};

window.switchTab = function(tabId) {
    // Hide all tab contents
    document.querySelectorAll('.tab-content').forEach(content => {
        content.classList.remove('active');
    });
    
    // Remove active class from all tab buttons
    document.querySelectorAll('.tab-button').forEach(button => {
        button.classList.remove('active');
    });
    
    // Show selected tab content
    document.getElementById(tabId).classList.add('active');
    
    // Add active class to clicked button
    const clickedButton = event.target;
    if (clickedButton) {
        clickedButton.classList.add('active');
    }
};

window.switchManageTab = function(tabId) {
    // Hide all tab contents
    document.querySelectorAll('.tab-content').forEach(content => {
        content.classList.remove('active');
    });
    
    // Remove active class from all tab buttons
    document.querySelectorAll('.tab-button').forEach(button => {
        button.classList.remove('active');
    });
    
    // Show selected tab content
    document.getElementById(tabId).classList.add('active');
    
    // Add active class to clicked button
    const clickedButton = event.target;
    if (clickedButton) {
        clickedButton.classList.add('active');
    }
};

// Remove duplicate API_BASE - using API_BASE_URL instead

// Initialize the application
document.addEventListener('DOMContentLoaded', function() {
    initializeNavigation();
    loadUsersForCurrentUserSelect();
    setupEventListeners();
    
    // Disable organization dropdown initially
    const orgSelect = document.getElementById('currentOrgSelect');
    if (orgSelect) {
        orgSelect.disabled = true;
        orgSelect.classList.add('disabled');
    }
    
    // Set initial selector state for default section (organizations)
    // This will show the "selection required" message since no user/org is selected
    toggleUserSelector('organisations');
});

// Navigation functionality
function initializeNavigation() {
    const navButtons = document.querySelectorAll('.nav-btn');
    const sections = document.querySelectorAll('.content-section');

    navButtons.forEach(button => {
        button.addEventListener('click', () => {
            const targetSection = button.getAttribute('data-section');
            
            // Update active button
            navButtons.forEach(btn => btn.classList.remove('active'));
            button.classList.add('active');
            
            // Show target section
            sections.forEach(section => {
                section.classList.remove('active');
                if (section.id === targetSection) {
                    section.classList.add('active');
                }
            });
            
            // Show/hide user selector based on section
            toggleUserSelector(targetSection);
            
            // Load data for the section
            loadSectionData(targetSection);
        });
    });
}

// Toggle selector visibility and content section state
function toggleUserSelector(section) {
    const orgSelector = document.getElementById('orgSelector');
    const userSelector = document.getElementById('userSelector');
    
    console.log('Toggling selectors for section:', section);
    
    // Always show user selector
    userSelector.style.display = 'flex';
    
    // For Organizations, Permissions, and Settings pages, hide org selector and only require user selection
    if (section === 'organisations' || section === 'permissions' || section === 'settings') {
        orgSelector.style.display = 'none';
        console.log(`${section} page: hiding org selector, only user selection required`);
        
        // Only check if user is selected for these pages
        if (!currentUserId) {
            toggleContentVisibility(section, false);
            updateSelectorWarningStates();
        } else {
            toggleContentVisibility(section, true);
            updateSelectorWarningStates();
        }
    } else {
        // For all other pages, show both selectors and require both selections
        orgSelector.style.display = 'flex';
        console.log('Other pages: showing both selectors, both selections required');
        
        // Load organizations for current user if not already loaded
        if (currentUserId && !currentOrgId) {
            loadOrganizationsForCurrentOrgSelect();
        }
        
        if (!currentOrgId || !currentUserId) {
            toggleContentVisibility(section, false);
            updateSelectorWarningStates();
        } else {
            toggleContentVisibility(section, true);
            updateSelectorWarningStates();
        }
    }
}

// Clear all content sections when user or organization changes
function clearAllContentSections() {
    const contentSections = [
        'usersList', 'rolesList', 'groupsList', 'permissionsList', 
        'gatewaysList', 'contentsList', 'userCompactResult'
    ];
    
    contentSections.forEach(sectionId => {
        const element = document.getElementById(sectionId);
        if (element) {
            element.innerHTML = '';
        }
    });
}

// Update warning states for both selectors
function updateSelectorWarningStates() {
    const orgSelect = document.getElementById('currentOrgSelect');
    const userSelect = document.getElementById('currentUserSelect');
    const orgSelector = document.getElementById('orgSelector');
    
    // Only check org selector if it's visible
    if (orgSelect && orgSelector && orgSelector.style.display !== 'none') {
        if (!currentOrgId) {
            orgSelect.classList.add('warning');
        } else {
            orgSelect.classList.remove('warning');
        }
    }
    
    if (userSelect) {
        if (!currentUserId) {
            userSelect.classList.add('warning');
        } else {
            userSelect.classList.remove('warning');
        }
    }
}

// Show user selection required message or load user's accessible data
function toggleContentVisibility(section, show) {
    const sectionContainer = document.getElementById(section);
    
    if (!sectionContainer) return;
    
    // For Organizations and Settings pages, only require user selection
    if (section === 'organisations' || section === 'settings') {
        if (show && currentUserId) {
            // User is selected, show the section content and load data
            loadSectionData(section);
        } else {
            // No user selected, show user selection required message
            const emptyStateHtml = `
                <div class="empty-state">
                    <i class="fas fa-user-lock"></i>
                    <h3>User Selection Required</h3>
                    <p>Please select a user from the dropdown above to access this section.</p>
                </div>
            `;
            
            // Hide all content and show empty state
            const allContent = sectionContainer.querySelectorAll('.section-header, .search-bar, .data-grid, .form-container, .user-compact-container, .settings-container');
            allContent.forEach(element => {
                if (element) element.style.display = 'none';
            });
            
            // Add or update empty state
            let emptyState = sectionContainer.querySelector('.empty-state');
            if (!emptyState) {
                emptyState = document.createElement('div');
                emptyState.className = 'empty-state';
                sectionContainer.appendChild(emptyState);
            }
            emptyState.innerHTML = emptyStateHtml;
            emptyState.style.display = 'block';
        }
    } else {
        // For all other pages, require both organization and user selection
        if (show && currentOrgId && currentUserId) {
            // Both organization and user are selected, show the section content and load data
            loadSectionData(section);
        } else {
            // No organization or user selected, show selection required message for all sections
            const emptyStateHtml = `
                <div class="empty-state">
                    <i class="fas fa-user-lock"></i>
                    <h3>Organization and User Selection Required</h3>
                    <p>Please select both an organization and a user from the dropdowns above to access this section.</p>
                </div>
            `;
            
            // Hide all content and show empty state
            const allContent = sectionContainer.querySelectorAll('.section-header, .search-bar, .data-grid, .form-container, .user-compact-container, .settings-container');
            allContent.forEach(element => {
                if (element) element.style.display = 'none';
            });
            
            // Add or update empty state
            let emptyState = sectionContainer.querySelector('.empty-state');
            if (!emptyState) {
                emptyState = document.createElement('div');
                emptyState.className = 'empty-state';
                sectionContainer.appendChild(emptyState);
            }
            emptyState.innerHTML = emptyStateHtml;
            emptyState.style.display = 'block';
        }
    }
}

function loadSectionData(section) {
    // Show all content elements for the section
    const sectionContainer = document.getElementById(section);
    if (sectionContainer) {
        const allContent = sectionContainer.querySelectorAll('.section-header, .search-bar, .data-grid, .form-container, .user-compact-container, .settings-container');
        allContent.forEach(element => {
            if (element) element.style.display = '';
        });
        
        // Hide empty state if it exists
        const emptyState = sectionContainer.querySelector('.empty-state');
        if (emptyState) {
            emptyState.style.display = 'none';
        }
    }
    
    switch(section) {
        case 'organisations':
            // Only load organizations if user is selected
            if (currentUserId) {
                loadOrganizations();
            }
            break;
        case 'users':
            // Load organizations for current user if not already loaded
            if (currentUserId && !currentOrgId) {
                loadOrganizationsForCurrentOrgSelect();
            }
            loadAllUsers();
            break;
        case 'roles':
            if (currentUserId && currentOrgId) {
                loadRolesByOrg(currentOrgId);
            }
            break;
        case 'groups':
            if (currentUserId) {
                console.log('🔥 Groups section activated - currentOrgId before loadOrganizationsForCurrentOrgSelect:', currentOrgId);
                loadOrganizationsForCurrentOrgSelect();
                if (currentOrgId) {
                    console.log('🔥 Loading groups for org:', currentOrgId);
                    loadGroupsByOrg(currentOrgId);
                }
            }
            break;
        case 'permissions':
            loadPermissions();
            break;
        case 'gateways':
            if (currentOrgId && currentUserId) {
                loadGatewaysByOrg(currentOrgId);
            } else if (!currentOrgId) {
                showToast('Please select an organization first', 'warning');
            } else if (!currentUserId) {
                showToast('Please select a user first', 'warning');
            }
            break;
        case 'contents':
            if (currentOrgId && currentUserId) {
                loadContentsByOrg(currentOrgId);
            } else if (!currentOrgId) {
                showToast('Please select an organization first', 'warning');
            } else if (!currentUserId) {
                showToast('Please select a user first', 'warning');
            }
            break;
        case 'user-compact':
            loadUsersForCompactSelect();
            // Ensure View JSON button is hidden initially
            const viewJsonBtn = document.getElementById('viewJsonBtn');
            if (viewJsonBtn) {
                viewJsonBtn.style.display = 'none';
            }
            break;
        case 'settings':
            loadUsersForAdminSelect();
            loadAdminUsersList();
            break;
    }
}

// Load organizations for current organization selector (called after user selection)
async function loadOrganizationsForCurrentOrgSelect() {
    try {
        if (!currentUserId) {
            console.log('No user selected, cannot load organizations');
            return;
        }
        
        console.log('Loading organizations for user:', currentUserId);
        
        // Use the selected userId to get organizations for that user
        const data = await apiCall('/api/orgs');
        console.log('Organizations for dropdown data received:', data);
        
        if (!data) {
            console.error('No data received from /orgs API');
            return;
        }
        
        const orgs = data.content || data;
        console.log('Organizations for dropdown processed:', orgs);
        
        if (!orgs || !Array.isArray(orgs)) {
            console.error('Invalid organizations data:', orgs);
            return;
        }
        
        const select = document.getElementById('currentOrgSelect');
        if (select) {
            // Store current selection before clearing
            const currentSelection = select.value;
            
            // Check if dropdown is already populated and current selection is valid
            if (currentSelection && orgs.some(org => org.id === currentSelection) && select.options.length > 1) {
                console.log('✅ Organization dropdown already populated with valid selection, skipping reload');
                return;
            }
            
            select.innerHTML = '<option value="">Select Organization</option>';
            orgs.forEach(org => {
                const option = document.createElement('option');
                option.value = org.id;
                option.textContent = org.displayName || org.name;
                select.appendChild(option);
            });
            
            // Restore previous selection if it's still valid
            if (currentSelection && orgs.some(org => org.id === currentSelection)) {
                select.value = currentSelection;
                currentOrgId = currentSelection;
                console.log('✅ Preserved organization selection:', currentSelection);
            } else if (currentSelection) {
                console.log('❌ Previous organization selection no longer valid, cleared. Previous:', currentSelection, 'Available orgs:', orgs.map(o => o.id));
            } else {
                console.log('ℹ️ No previous organization selection to preserve');
            }
            
            // Enable the organization dropdown
            select.disabled = false;
            select.classList.remove('disabled');
            
            // Remove existing event listeners to prevent duplicates
            const newSelect = select.cloneNode(true);
            // Preserve the current value before replacing
            const preservedValue = select.value;
            select.parentNode.replaceChild(newSelect, select);
            
            // Restore the preserved value after replacement
            if (preservedValue) {
                newSelect.value = preservedValue;
                currentOrgId = preservedValue;
            }
            
            // Add change event listener to the new element
            newSelect.addEventListener('change', function() {
                currentOrgId = this.value;
                console.log('🔄 Organization dropdown changed to:', currentOrgId, 'from:', this.previousValue);
                
                // Update content visibility
                const activeSection = document.querySelector('.content-section.active');
                if (activeSection) {
                    const sectionId = activeSection.id;
                    // For settings page, only check user selection, not organization
                    if (sectionId === 'settings') {
                        toggleContentVisibility(sectionId, currentUserId);
                    } else {
                        toggleContentVisibility(sectionId, currentOrgId && currentUserId);
                    }
                    
                    // If user compact section is active, reload users for that org
                    if (sectionId === 'user-compact') {
                        loadUsersForCompactSelect();
                    }
                    // If gateways or contents section is active, reload resources for the new org
                    if (sectionId === 'gateways' && currentUserId) {
                        loadGatewaysByOrg(currentOrgId);
                    }
                    if (sectionId === 'contents' && currentUserId) {
                        loadContentsByOrg(currentOrgId);
                    }
                }
                
                updateSelectorWarningStates();
            });
            
            console.log('Organization dropdown populated successfully with', orgs.length, 'organizations');
        } else {
            console.error('Organization select element not found');
        }
    } catch (error) {
        console.error('Error loading organizations for dropdown:', error);
        const errorMessage = error.message || 'Failed to load organizations for selected user';
        showToast(errorMessage, 'error');
    }
}

// Remove duplicate loadUsersForCurrentUserSelect function - using the simpler one defined earlier

function setupEventListeners() {

    
    // Roles search functionality
    document.getElementById('roleSearch')?.addEventListener('input', function() {
        const searchTerm = this.value.toLowerCase();
        if (searchTerm) {
            searchRoles(searchTerm);
        } else if (currentOrgId) {
            loadRolesByOrg(currentOrgId);
        }
    });
    
    
    
    // Organization dropdowns removed - using top organization selector
}

// Remove duplicate apiCall function - using the first one that uses API_BASE_URL

// Special API call for group resource management (without user ID requirement)
async function groupResourceApiCall(endpoint, options = {}) {
    const finalOptions = {
        method: 'GET',
        headers: {
            'Content-Type': 'application/json',
            ...options.headers
        },
        ...options
    };

    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, finalOptions);
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const contentType = response.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
            return await response.json();
        }
        
        return await response.text();
    } catch (error) {
        console.error('Group resource API call failed:', error);
        throw error;
    }
}

// Toast notification
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type}`;
    toast.classList.add('show');
    
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// Modal functions
function showModal(modalId) {
    console.log('showModal called with modalId:', modalId);
    const modalElement = document.getElementById(modalId);
    if (modalElement) {
        modalElement.style.display = 'block';
        console.log('Modal displayed successfully');
    } else {
        console.error('Modal element not found:', modalId);
    }
}

function closeModal(modalId) {
    document.getElementById(modalId).style.display = 'none';
    resetForm(modalId);
    currentEditingId = null;
    
    // Organization fields removed - using top organization selector
}

function resetForm(modalId) {
    const form = document.querySelector(`#${modalId} form`);
    if (form) {
        form.reset();
    }
}

// Organization Functions
async function loadOrganizations() {
    try {
        const data = await apiCall('/api/orgs');
        console.log('Organizations data received:', data);
        organizations = data.content || data;
        console.log('Organizations processed:', organizations);
        
        try {
            displayOrganizations(organizations);
            console.log('Organizations displayed successfully');
        } catch (displayError) {
            console.error('Error displaying organizations:', displayError);
            showToast('Error displaying organizations: ' + displayError.message, 'error');
        }
    } catch (error) {
        console.error('Error in loadOrganizations:', error);
        // Don't show duplicate error toast - apiCall already shows it
    }
}

function displayOrganizations(orgs) {
    const container = document.getElementById('organisationsList');
    
    if (!orgs || orgs.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-building"></i>
                <h3>No Organizations Found</h3>
                <p>Create your first organization to get started.</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = orgs.map(org => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${org.displayName || org.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editOrganization('${org.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    ${org.isTrialOrg ? `
                    <button class="btn btn-warning" onclick="extendTrialOrg('${org.id}')">
                        <i class="fas fa-clock"></i> Extend Trial
                    </button>
                    <button class="btn btn-danger" onclick="endTrialOrg('${org.id}')">
                        <i class="fas fa-stop"></i> End Trial
                    </button>
                    ` : ''}
                    <button class="btn btn-danger" onclick="deleteOrganization('${org.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${org.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Display Name:</span>
                    <span class="data-value">${org.displayName || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">ID:</span>
                    <span class="data-value">${org.id}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Type:</span>
                    <span class="data-value">
                        ${org.isTrialOrg ? 
                            `<span class="trial-badge">Trial Organization</span>` : 
                            'Regular Organization'
                        }
                    </span>
                </div>
                <div class="data-item">
                    <span class="data-label">Status:</span>
                    <span class="data-value">
                        ${org.isActive ? 
                            `<span class="status-active">Active</span>` : 
                            `<span class="status-inactive">Inactive</span>`
                        }
                    </span>
                </div>
                ${org.isTrialOrg && org.validTill ? `
                <div class="data-item">
                    <span class="data-label">Valid Until:</span>
                    <span class="data-value">${new Date(org.validTill).toLocaleDateString()}</span>
                </div>
                ` : ''}
            </div>
        </div>
    `).join('');
}

function showCreateOrgModal() {
    document.getElementById('orgModalTitle').textContent = 'Create Organization';
    showModal('orgModal');
}

async function saveOrganization() {
    const name = document.getElementById('orgName').value;
    const displayName = document.getElementById('orgDisplayName').value;
    const isTrialOrg = document.getElementById('orgIsTrial').checked;
    
    if (!name) {
        showToast('Organization name is required', 'error');
        return;
    }
    
    const orgData = {
        name: name,
        displayName: displayName,
        isTrialOrg: isTrialOrg
    };
    
    try {
        if (currentEditingId) {
            await apiCall(`/api/orgs/${currentEditingId}`, {
                method: 'PUT',
                body: JSON.stringify(orgData)
            });
            showToast('Organization updated successfully', 'success');
        } else {
            await apiCall('/api/orgs', {
                method: 'POST',
                body: JSON.stringify(orgData)
            });
            showToast('Organization created successfully', 'success');
        }
        
        closeModal('orgModal');
        loadOrganizations();
    } catch (error) {
        const errorMessage = error.message || 'Failed to save organization';
        showToast(errorMessage, 'error');
    }
}

async function editOrganization(id) {
    const org = organizations.find(o => o.id === id);
    if (!org) return;
    
    currentEditingId = id;
    document.getElementById('orgModalTitle').textContent = 'Edit Organization';
    document.getElementById('orgName').value = org.name;
    document.getElementById('orgDisplayName').value = org.displayName || '';
    document.getElementById('orgIsTrial').checked = org.isTrialOrg || false;
    showModal('orgModal');
}

async function extendTrialOrg(id) {
    if (!confirm('Are you sure you want to extend the trial period for this organization?')) return;
    
    try {
        await apiCall(`/api/orgs/${id}/extend-trial`, {
            method: 'PUT'
        });
        showToast('Trial period extended successfully', 'success');
        loadOrganizations(); // Refresh the list
    } catch (error) {
        console.error('Failed to extend trial period:', error);
        const errorMessage = error.message || 'Failed to extend trial period';
        showToast(errorMessage, 'error');
    }
}

async function endTrialOrg(id) {
    if (!confirm('Are you sure you want to end the trial period for this organization? This will make it inactive.')) return;
    
    try {
        await apiCall(`/api/orgs/${id}/end-trial`, {
            method: 'PUT'
        });
        showToast('Trial period ended successfully', 'success');
        loadOrganizations(); // Refresh the list
    } catch (error) {
        console.error('Failed to end trial period:', error);
        const errorMessage = error.message || 'Failed to end trial period';
        showToast(errorMessage, 'error');
    }
}

async function deleteOrganization(id) {
    if (!confirm('Are you sure you want to delete this organization?')) return;
    
    try {
        await apiCall(`/api/orgs/${id}`, { method: 'DELETE' });
        showToast('Organization deleted successfully', 'success');
        loadOrganizations();
    } catch (error) {
        const errorMessage = error.message || 'Failed to delete organization';
        showToast(errorMessage, 'error');
    }
}

function searchOrganizations() {
    const searchTerm = document.getElementById('orgSearch').value.toLowerCase();
    const filtered = organizations.filter(org => 
        org.name.toLowerCase().includes(searchTerm) ||
        (org.displayName && org.displayName.toLowerCase().includes(searchTerm))
    );
    displayOrganizations(filtered);
}

// User Functions
async function loadAllUsers() {
    console.log('loadAllUsers called');
    try {
        if (!currentOrgId) {
            console.log('No organization selected, cannot load users');
            showToast('Please select an organization first', 'warning');
            return;
        }
        
        const data = await apiCall(`/api/orgs/${currentOrgId}/users`);
        const usersData = data.content || data;
        console.log('Users data loaded:', usersData.length, 'users');
        users = usersData;
        await displayUsersWithOrganizations(usersData);
        console.log('Users display updated');
    } catch (error) {
        console.error('Error in loadAllUsers:', error);
        const errorMessage = error.message || 'Failed to load users';
        showToast(errorMessage, 'error');
    }
}

async function loadUsersByOrg(orgId) {
    try {
        const data = await apiCall(`/api/orgs/${orgId}/users`);
        users = data.content || data;
        displayUsers(users);
    } catch (error) {
        const errorMessage = error.message || 'Failed to load users';
        showToast(errorMessage, 'error');
    }
}

async function displayUsersWithOrganizations(userList) {
    const container = document.getElementById('usersList');
    
    if (!userList || userList.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-users"></i>
                <h3>No Users Found</h3>
                <p>Create your first user to get started.</p>
            </div>
        `;
        return;
    }
    
    // Load groups for each user in the current organization
    const usersWithGroups = await Promise.all(userList.map(async (user) => {
        try {
            let userGroups = [];
            if (currentOrgId) {
                // Load user's groups for the current organization
                const groups = await apiCall(`/api/orgs/${currentOrgId}/users/${user.id}/groups`);
                userGroups = groups || [];
            }
            return { ...user, groups: userGroups };
        } catch (error) {
            console.error(`Error loading groups for user ${user.id}:`, error);
            return { ...user, groups: [] };
        }
    }));
    
    container.innerHTML = usersWithGroups.map(user => {
        const orgNames = 'Click "Manage Organizations" to view';
        
        // Display user's groups for the current organization
        let groupsDisplay = '';
        if (user.groups && user.groups.length > 0) {
            const groupNames = user.groups.map(group => group.name).join(', ');
            groupsDisplay = groupNames;
        } else {
            groupsDisplay = 'No groups assigned';
        }
            
        const orgButtons = `
            <button class="btn btn-sm btn-info" onclick="showUserOrgManagementModal('${user.id}', '${user.firstName} ${user.lastName}')">
                <i class="fas fa-building"></i> Manage Organizations
            </button>
        `;
            

            
        return `
            <div class="data-card">
                <div class="data-card-header">
                    <div class="data-card-title">${user.firstName} ${user.lastName}</div>
                    <div class="data-card-actions">
                        <button class="btn btn-secondary" onclick="editUser('${user.id}')">
                            <i class="fas fa-edit"></i> Edit
                        </button>
                        <button class="btn btn-danger" onclick="showDeleteUserModal('${user.id}', '${user.firstName} ${user.lastName}')">
                            <i class="fas fa-trash"></i> Delete
                        </button>
                    </div>
                </div>
                <div class="data-card-content">
                    <div class="data-item">
                        <span class="data-label">Username:</span>
                        <span class="data-value">${user.username}</span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">ID:</span>
                        <span class="data-value">${user.id}</span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">Email:</span>
                        <span class="data-value">${user.email}</span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">First Name:</span>
                        <span class="data-value">${user.firstName}</span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">Last Name:</span>
                        <span class="data-value">${user.lastName}</span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">Portal Admin Status:</span>
                        <span class="data-value">
                            ${user.superAdmin ? 'Super Admin' : user.admin ? 'Admin' : 'N/A'}
                        </span>
                    </div>
                    <div class="data-item">
                        <span class="data-label">Groups:</span>
                        <div class="data-value">${groupsDisplay}</div>
                    </div>

                </div>
            </div>
        `;
    }).join('');
}

function displayUsers(userList) {
    const container = document.getElementById('usersList');
    
    if (!userList || userList.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-users"></i>
                <h3>No Users Found</h3>
                <p>Create your first user to get started.</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = userList.map(user => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${user.firstName} ${user.lastName}</div>
                <div class="data-card-actions">
                    <button class="btn btn-success" onclick="activateUser('${user.id}')">
                        <i class="fas fa-check"></i> Activate
                    </button>
                    <button class="btn btn-warning" onclick="deactivateUser('${user.id}')">
                        <i class="fas fa-pause"></i> Deactivate
                    </button>
                    <button class="btn btn-secondary" onclick="editUser('${user.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteUser('${user.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Username:</span>
                    <span class="data-value">${user.username}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">ID:</span>
                    <span class="data-value">${user.id}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Email:</span>
                    <span class="data-value">${user.email}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">First Name:</span>
                    <span class="data-value">${user.firstName}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Last Name:</span>
                    <span class="data-value">${user.lastName}</span>
                </div>
            </div>
        </div>
    `).join('');
}

function showCreateUserModal() {
    document.getElementById('userModalTitle').textContent = 'Create User';
    // Reset form fields
    document.getElementById('userUsername').value = '';
    document.getElementById('userEmail').value = '';
    document.getElementById('userFirstName').value = '';
    document.getElementById('userLastName').value = '';
    
    showModal('userModal');
}

async function saveUser() {
    const username = document.getElementById('userUsername').value;
    const email = document.getElementById('userEmail').value;
    const firstName = document.getElementById('userFirstName').value;
    const lastName = document.getElementById('userLastName').value;
    
    if (!username || !email || !firstName || !lastName) {
        showToast('All fields are required', 'error');
        return;
    }
    
    if (!currentOrgId) {
        showToast('Please select an organization first', 'error');
        return;
    }
    
    const userData = {
        username: username,
        email: email,
        firstName: firstName,
        lastName: lastName
    };
    
    try {
        
        if (currentEditingId) {
            await apiCall(`/api/orgs/${currentOrgId}/users/${currentEditingId}`, {
                method: 'PUT',
                body: JSON.stringify(userData)
            });
            showToast('User updated successfully', 'success');
        } else {
            await apiCall(`/api/orgs/${currentOrgId}/users`, {
                method: 'POST',
                body: JSON.stringify(userData)
            });
            showToast('User created successfully', 'success');
        }
        
        closeModal('userModal');
        loadAllUsers();
    } catch (error) {
        const errorMessage = error.message || 'Failed to save user';
        showToast(errorMessage, 'error');
    }
}

async function editUser(id) {
    const user = users.find(u => u.id === id);
    if (!user) return;
    
    currentEditingId = id;
    document.getElementById('userModalTitle').textContent = 'Edit User';
    document.getElementById('userUsername').value = user.username;
    document.getElementById('userEmail').value = user.email;
    document.getElementById('userFirstName').value = user.firstName;
    document.getElementById('userLastName').value = user.lastName;
    showModal('userModal');
}

function showDeleteUserModal(userId, userName) {
    // Set user (readonly)
    document.getElementById('deleteUserUserId').value = `${userName} (${userId})`;
    
    // Store the userId for later use
    document.getElementById('deleteUserModal').setAttribute('data-user-id', userId);
    
    showModal('deleteUserModal');
}

async function confirmDeleteUser() {
    const userId = document.getElementById('deleteUserModal').getAttribute('data-user-id');
    
    if (!currentOrgId) {
        showToast('Please select an organization first', 'error');
        return;
    }
    
    if (!confirm('Are you sure you want to remove this user from the current organization?')) {
        return;
    }
    
    try {
        await apiCall(`/api/orgs/${currentOrgId}/users/${userId}`, { method: 'DELETE' });
        showToast('User removed from organization successfully', 'success');
        closeModal('deleteUserModal');
        loadAllUsers();
    } catch (error) {
        const errorMessage = error.message || 'Failed to remove user from organization';
        showToast(errorMessage, 'error');
    }
}



function searchUsers() {
    const searchTerm = document.getElementById('userSearch').value.toLowerCase();
    
    if (!searchTerm) {
        // If no search term, reload all users
        loadAllUsers();
        return;
    }
    
    // Filter the current users
    const filtered = users.filter(user => 
        user.username.toLowerCase().includes(searchTerm) ||
        user.email.toLowerCase().includes(searchTerm) ||
        user.firstName.toLowerCase().includes(searchTerm) ||
        user.lastName.toLowerCase().includes(searchTerm)
    );
    displayUsersWithOrganizations(filtered);
}

function searchRoles(searchTerm) {
    if (!searchTerm) {
        // If no search term, reload roles for current org
        if (currentOrgId) {
            loadRolesByOrg(currentOrgId);
        }
        return;
    }
    
    // Filter the current roles
    const filtered = roles.filter(role => 
        role.name.toLowerCase().includes(searchTerm) ||
        (role.description && role.description.toLowerCase().includes(searchTerm))
    );
    displayRoles(filtered);
}

// User-Organization Management Functions
async function showAddUserToOrgModal() {
    try {
        // Load users and organizations for the dropdowns
        let usersData;
        try {
            usersData = await apiCall('/api/portal/users');
        } catch (error) {
            console.log('Portal users endpoint failed, using fallback:', error);
            usersData = await apiCall('/api/orgs/68be97880711c6111c92c24d/users');
        }
        
        const orgsData = await apiCall('/api/orgs');
        
        const userSelect = document.getElementById('addUserToOrgUserId');
        const orgSelect = document.getElementById('addUserToOrgOrgId');
        
        // Populate user dropdown
        userSelect.innerHTML = '<option value="">Select User</option>';
        usersData.forEach(user => {
            userSelect.innerHTML += `<option value="${user.id}">${user.firstName} ${user.lastName} (${user.username})</option>`;
        });
        
        // Populate organization dropdown
        orgSelect.innerHTML = '<option value="">Select Organization</option>';
        orgsData.forEach(org => {
            orgSelect.innerHTML += `<option value="${org.id}">${org.displayName || org.name}</option>`;
        });
        
        showModal('addUserToOrgModal');
    } catch (error) {
        const errorMessage = error.message || 'Failed to load data for modal';
        showToast(errorMessage, 'error');
    }
}

async function showRemoveUserFromOrgModal() {
    try {
        // Load users and organizations for the dropdowns
        let usersData;
        try {
            usersData = await apiCall('/api/portal/users');
        } catch (error) {
            console.log('Portal users endpoint failed, using fallback:', error);
            usersData = await apiCall('/api/orgs/68be97880711c6111c92c24d/users');
        }
        
        const orgsData = await apiCall('/api/orgs');
        
        const userSelect = document.getElementById('removeUserFromOrgUserId');
        const orgSelect = document.getElementById('removeUserFromOrgOrgId');
        
        // Populate user dropdown
        userSelect.innerHTML = '<option value="">Select User</option>';
        usersData.forEach(user => {
            userSelect.innerHTML += `<option value="${user.id}">${user.firstName} ${user.lastName} (${user.username})</option>`;
        });
        
        // Populate organization dropdown
        orgSelect.innerHTML = '<option value="">Select Organization</option>';
        orgsData.forEach(org => {
            orgSelect.innerHTML += `<option value="${org.id}">${org.displayName || org.name}</option>`;
        });
        
        showModal('removeUserFromOrgModal');
    } catch (error) {
        const errorMessage = error.message || 'Failed to load data for modal';
        showToast(errorMessage, 'error');
    }
}

async function addUserToOrganization() {
    const userId = document.getElementById('addUserToOrgUserId').value;
    const orgId = document.getElementById('addUserToOrgOrgId').value;
    const invitedBy = document.getElementById('addUserToOrgInvitedBy').value;
    
    if (!userId || !orgId || !invitedBy) {
        showToast('Please fill in all fields', 'warning');
        return;
    }
    
    try {
        const params = new URLSearchParams({
            userId: userId,
            orgId: orgId,
            invitedBy: invitedBy
        });
        
        await apiCall(`/api/orgs/${orgId}/users`, { method: 'POST', body: JSON.stringify(userData) });
        showToast('User added to organization successfully', 'success');
        closeModal('addUserToOrgModal');
        
        // Clear form
        document.getElementById('addUserToOrgForm').reset();
        
        // Refresh user list to show updated organization associations
        loadAllUsers();
    } catch (error) {
        const errorMessage = error.message || 'Failed to add user to organization';
        showToast(errorMessage, 'error');
    }
}

async function removeUserFromOrganization() {
    const userId = document.getElementById('removeUserFromOrgUserId').value;
    const orgId = document.getElementById('removeUserFromOrgOrgId').value;
    
    if (!userId || !orgId) {
        showToast('Please select both user and organization', 'warning');
        return;
    }
    
    if (!confirm('Are you sure you want to remove this user from the organization?')) {
        return;
    }
    
    try {
        const params = new URLSearchParams({
            userId: userId,
            orgId: orgId
        });
        
        await apiCall(`/api/orgs/${orgId}/users/${userId}`, { method: 'DELETE' });
        showToast('User removed from organization successfully', 'success');
        closeModal('removeUserFromOrgModal');
        
        // Clear form
        document.getElementById('removeUserFromOrgForm').reset();
        
        // Refresh user list to show updated organization associations
        loadAllUsers();
    } catch (error) {
        const errorMessage = error.message || 'Failed to remove user from organization';
        showToast(errorMessage, 'error');
    }
}

async function addUserToOrgDirect(userId, userName) {
    try {
        // Load organizations for the dropdown
        const orgsData = await apiCall('/api/orgs');
        
        // Create a simple prompt for organization selection
        const orgOptions = orgsData.map(org => `${org.id}:${org.displayName || org.name}`).join('\n');
        const orgId = prompt(`Select organization ID for ${userName}:\n\n${orgOptions}`);
        
        if (!orgId) return;
        
        const invitedBy = prompt('Enter your username (who is inviting):');
        if (!invitedBy) return;
        
        const params = new URLSearchParams({
            userId: userId,
            orgId: orgId,
            invitedBy: invitedBy
        });
        
        await apiCall(`/api/orgs/${orgId}/users`, { method: 'POST', body: JSON.stringify(userData) });
        showToast('User added to organization successfully', 'success');
        
        // Refresh user list
        loadAllUsers();
    } catch (error) {
        const errorMessage = error.message || 'Failed to add user to organization';
        showToast(errorMessage, 'error');
    }
}

async function removeUserFromOrgDirect(userId, orgId, orgName) {
    if (!confirm(`Are you sure you want to remove this user from ${orgName}?`)) {
        return false; // Prevent any default behavior
    }
    
    try {
        const params = new URLSearchParams({
            userId: userId,
            orgId: orgId
        });
        
        const response = await apiCall(`/v1/org-users/remove?${params}`, { method: 'DELETE' });
        
        showToast('User removed from organization successfully', 'success');
        
        // Check if we're in the organization management modal
        const modal = document.getElementById('userOrgManagementModal');
        const userNameElement = document.getElementById('userOrgManagementUserId');
        
        if (modal && modal.style.display === 'block' && userNameElement && userNameElement.value) {
            // Modal is open, refresh just the current organizations display
            try {
                const userName = userNameElement.value.split(' (')[0];
                
                // Reload user's current organizations
                const userOrgs = []; // Will be populated when we have the proper endpoint
                const allOrgs = await apiCall('/api/orgs');
                
                // Update current organizations display
                const currentOrgsDiv = document.getElementById('userOrgManagementCurrentOrgs');
                if (userOrgs && userOrgs.length > 0) {
                    currentOrgsDiv.innerHTML = userOrgs.map(org => `
                        <div class="group-item">
                            <span>${org.displayName || org.name}</span>
                            <button class="btn btn-sm btn-danger" onclick="removeUserFromOrgDirect('${userId}', '${org.id}', '${org.displayName || org.name}')">
                                <i class="fas fa-times"></i> Remove
                            </button>
                        </div>
                    `).join('');
                } else {
                    currentOrgsDiv.innerHTML = '<span class="text-muted">No organizations assigned</span>';
                }
                
                // Update available organizations dropdown
                const assignedOrgIds = userOrgs.map(org => org.id);
                const availableOrgsFiltered = allOrgs.filter(org => !assignedOrgIds.includes(org.id));
                
                const orgSelect = document.getElementById('userOrgManagementAddOrg');
                orgSelect.innerHTML = '<option value="">Select Organization to Add</option>';
                availableOrgsFiltered.forEach(org => {
                    orgSelect.innerHTML += `<option value="${org.id}">${org.displayName || org.name}</option>`;
                });
                
            } catch (modalError) {
                console.error('Error refreshing modal:', modalError);
                showToast('Operation completed, but failed to refresh display', 'warning');
            }
        } else {
            // Modal is not open, refresh user list only if we're on the users page
            const currentSection = document.querySelector('.content-section.active');
            if (currentSection && currentSection.id === 'users') {
                loadAllUsers();
            }
        }
        
        return false; // Prevent any default behavior
    } catch (error) {
        console.error('Error removing user from organization:', error);
        showToast('Failed to remove user from organization: ' + (error.message || 'Unknown error'), 'error');
        return false; // Prevent any default behavior
    }
}

// User-specific Organization and Group Management
async function showUserOrgManagementModal(userId, userName) {
    try {
        // Load all available organizations (user's organizations will be loaded separately)
        const allOrgs = await apiCall('/api/orgs');
        const userOrgs = []; // Will be populated when we have the proper endpoint
        
        // Set user (readonly)
        document.getElementById('userOrgManagementUserId').value = `${userName} (${userId})`;
        
        // Display current organizations
        const currentOrgsDiv = document.getElementById('userOrgManagementCurrentOrgs');
        if (userOrgs && userOrgs.length > 0) {
            currentOrgsDiv.innerHTML = userOrgs.map(org => `
                <div class="group-item">
                    <span>${org.displayName || org.name}</span>
                    <button class="btn btn-sm btn-danger" onclick="event.preventDefault(); removeUserFromOrgDirect('${userId}', '${org.id}', '${org.displayName || org.name}'); return false;">
                        <i class="fas fa-times"></i> Remove
                    </button>
                </div>
            `).join('');
        } else {
            currentOrgsDiv.innerHTML = '<span class="text-muted">No organizations assigned</span>';
        }
        
        // Populate available organizations dropdown (excluding already assigned ones)
        const assignedOrgIds = userOrgs.map(org => org.id);
        const availableOrgsFiltered = allOrgs.filter(org => !assignedOrgIds.includes(org.id));
        
        const orgSelect = document.getElementById('userOrgManagementAddOrg');
        orgSelect.innerHTML = '<option value="">Select Organization to Add</option>';
        availableOrgsFiltered.forEach(org => {
            orgSelect.innerHTML += `<option value="${org.id}">${org.displayName || org.name}</option>`;
        });
        
        showModal('userOrgManagementModal');
    } catch (error) {
        const errorMessage = error.message || 'Failed to load organization data';
        showToast(errorMessage, 'error');
    }
}

async function addUserToOrganizationFromModal() {
    const userId = document.getElementById('userOrgManagementUserId').value.match(/\(([^)]+)\)/)?.[1]; // Extract userId from display text
    const orgId = document.getElementById('userOrgManagementAddOrg').value;
    const invitedBy = document.getElementById('userOrgManagementInvitedBy').value;
    
    if (!userId || !orgId || !invitedBy) {
        showToast('Please fill in all fields', 'warning');
        return;
    }
    
    try {
        const params = new URLSearchParams({
            userId: userId,
            orgId: orgId,
            invitedBy: invitedBy
        });
        
        await apiCall(`/api/orgs/${orgId}/users`, { method: 'POST', body: JSON.stringify(userData) });
        showToast('User added to organization successfully', 'success');
        
        // Refresh just the current organizations display without full modal reload
        try {
            // Reload user's current organizations
            const userOrgs = []; // Will be populated when we have the proper endpoint
            const allOrgs = await apiCall('/api/orgs');
            
            // Update current organizations display
            const currentOrgsDiv = document.getElementById('userOrgManagementCurrentOrgs');
            if (userOrgs && userOrgs.length > 0) {
                currentOrgsDiv.innerHTML = userOrgs.map(org => `
                    <div class="group-item">
                        <span>${org.displayName || org.name}</span>
                        <button class="btn btn-sm btn-danger" onclick="event.preventDefault(); removeUserFromOrgDirect('${userId}', '${org.id}', '${org.displayName || org.name}'); return false;">
                            <i class="fas fa-times"></i> Remove
                        </button>
                    </div>
                `).join('');
            } else {
                currentOrgsDiv.innerHTML = '<span class="text-muted">No organizations assigned</span>';
            }
            
            // Update available organizations dropdown
            const assignedOrgIds = userOrgs.map(org => org.id);
            const availableOrgsFiltered = allOrgs.filter(org => !assignedOrgIds.includes(org.id));
            
            const orgSelect = document.getElementById('userOrgManagementAddOrg');
            orgSelect.innerHTML = '<option value="">Select Organization to Add</option>';
            availableOrgsFiltered.forEach(org => {
                orgSelect.innerHTML += `<option value="${org.id}">${org.displayName || org.name}</option>`;
            });
            
            // Clear the form fields
            document.getElementById('userOrgManagementInvitedBy').value = '';
            
        } catch (refreshError) {
            console.error('Error refreshing modal after add:', refreshError);
            showToast('Organization added successfully, but failed to refresh display', 'warning');
        }
    } catch (error) {
        showToast('Failed to add user to organization', 'error');
    }
}

async function showUserGroupManagementModal(userId, orgId, orgName) {
    try {
        // Load user's current groups in this organization
        const [userGroups, availableGroups] = await Promise.all([
            apiCall(`/api/orgs/${orgId}/users/${userId}/groups`),
            apiCall(`/api/orgs/${orgId}/groups`)
        ]);
        
        // Set user and organization (readonly)
        document.getElementById('userGroupManagementUserId').value = userId;
        document.getElementById('userGroupManagementOrgId').value = `${orgName} (${orgId})`;
        
        // Display current groups
        const currentGroupsDiv = document.getElementById('userGroupManagementCurrentGroups');
        if (userGroups && userGroups.length > 0) {
            currentGroupsDiv.innerHTML = userGroups.map(group => `
                <div class="group-item">
                    <span>${group.name}</span>
                    <button class="btn btn-sm btn-danger" onclick="removeUserFromGroupDirect('${userId}', '${group.id}', 'User', '${group.name}')">
                        <i class="fas fa-times"></i> Remove
                    </button>
                </div>
            `).join('');
        } else {
            currentGroupsDiv.innerHTML = '<span class="text-muted">No groups assigned</span>';
        }
        
        // Populate available groups dropdown (excluding already assigned ones)
        const assignedGroupIds = userGroups.map(g => g.id);
        const availableGroupsFiltered = availableGroups.filter(group => !assignedGroupIds.includes(group.id));
        
        const groupSelect = document.getElementById('userGroupManagementAddGroup');
        groupSelect.innerHTML = '<option value="">Select Group to Add</option>';
        availableGroupsFiltered.forEach(group => {
            groupSelect.innerHTML += `<option value="${group.id}">${group.name} - ${group.description || 'No description'}</option>`;
        });
        
        showModal('userGroupManagementModal');
    } catch (error) {
        const errorMessage = error.message || 'Failed to load group data';
        showToast(errorMessage, 'error');
    }
}

async function addUserToGroupFromModal() {
    const userId = document.getElementById('userGroupManagementUserId').value;
    const orgId = document.getElementById('userGroupManagementOrgId').value.match(/\(([^)]+)\)/)?.[1]; // Extract orgId from display text
    const groupId = document.getElementById('userGroupManagementAddGroup').value;
    const assignedBy = document.getElementById('userGroupManagementAssignedBy').value;
    
    if (!userId || !orgId || !groupId || !assignedBy) {
        showToast('Please fill in all fields', 'warning');
        return;
    }
    
    try {
        await apiCall(`/api/orgs/${orgId}/groups/${groupId}/bulk-assign-members`, {
            method: 'POST',
            body: JSON.stringify({
                userIds: [userId],
            assignedBy: assignedBy
            })
        });
        showToast('User added to group successfully', 'success');
        
        // Refresh the modal if it's open, otherwise refresh user list
        const modal = document.getElementById('userGroupManagementModal');
        if (modal.style.display === 'block') {
            // Modal is open, refresh it
            const orgId = document.getElementById('userGroupManagementOrgId').value.match(/\(([^)]+)\)/)?.[1];
            const orgName = document.getElementById('userGroupManagementOrgId').value.split(' (')[0];
            await showUserGroupManagementModal(userId, orgId, orgName);
        } else {
            // Modal is closed, refresh user list
            loadAllUsers();
        }
    } catch (error) {
        showToast('Failed to add user to group: ' + (error.message || 'Unknown error'), 'error');
    }
}

async function removeUserFromGroupDirect(userId, groupId, userName, groupName) {
    console.log('removeUserFromGroupDirect called with:', { userId, groupId, userName, groupName });
    
    if (!confirm(`Are you sure you want to remove ${userName} from ${groupName}?`)) {
        console.log('User cancelled the removal');
        return;
    }
    
    console.log('User confirmed removal, proceeding...');
    
    try {
        const params = new URLSearchParams({
            userId: userId,
            groupId: groupId
        });
        
        console.log('Making API call to remove user from group...');
        await apiCall(`/api/orgs/${orgId}/groups/${groupId}/bulk-unassign-members`, {
            method: 'POST',
            body: JSON.stringify({
                userIds: [userId]
            })
        });
        console.log('API call successful');
        showToast('User removed from group successfully', 'success');
        
        // Simple approach: just remove the user element from the DOM if modal is open
        const groupUserModal = document.getElementById('groupUserManagementModal');
        if (groupUserModal && groupUserModal.style.display === 'block') {
            console.log('Modal is open, removing user element from DOM');
            
            // Find and remove the user element from the current users list
            const currentUsersDiv = document.getElementById('groupUserManagementCurrentUsers');
            const userElements = currentUsersDiv.querySelectorAll('.group-item');
            
            for (const userElement of userElements) {
                const spanElement = userElement.querySelector('span');
                if (spanElement && spanElement.textContent.includes(userName)) {
                    console.log('Found user element, removing it');
                    userElement.remove();
                    break;
                }
            }
            
            // If no users left, show "No users assigned" message
            const remainingUsers = currentUsersDiv.querySelectorAll('.group-item');
            if (remainingUsers.length === 0) {
                currentUsersDiv.innerHTML = '<span class="text-muted">No users assigned</span>';
            }
            
            console.log('User element removed from DOM');
        } else {
            console.log('Modal is not open, no DOM update needed');
        }
        
    } catch (error) {
        console.error('Error removing user from group:', error);
        showToast('Failed to remove user from group', 'error');
    }
}

// Group User Management Functions
let currentGroupUsers = [];
let availableGroupUsers = [];

async function showGroupUserManagementModal(groupId, groupName, orgName) {
    try {
        console.log('showGroupUserManagementModal called with:', { groupId, groupName, orgName });
        
        // Get orgId from the group data
        const group = groups.find(g => g.id === groupId);
        if (!group || !group.orgId) {
            showToast('Group organization not found', 'error');
            return;
        }
        const orgId = group.orgId;
        
        // Set group info
        document.getElementById('groupUserManagementGroupId').value = groupId;
        document.getElementById('groupUserManagementGroupName').value = `${groupName} (${orgName})`;
        
        // Load users for the group
        await loadGroupUsers(groupId, orgId);
        
        showModal('groupUserManagementModal');
    } catch (error) {
        console.error('Error in showGroupUserManagementModal:', error);
        showToast('Failed to load group user data', 'error');
    }
}

async function loadGroupUsers(groupId, orgId) {
    try {
        console.log('Loading users for groupId:', groupId, 'orgId:', orgId);
        
        // Load users in this group and users who are not members of this group
        const [groupUsers, nonMembers] = await Promise.all([
            apiCall(`/api/orgs/${orgId}/groups/${groupId}/members`),
            apiCall(`/api/orgs/${orgId}/groups/${groupId}/non-members`)
        ]);
        
        const groupUsersList = groupUsers.content || groupUsers || [];
        const nonMembersList = nonMembers.content || nonMembers || [];
        
        console.log('Raw group users from API:', groupUsersList);
        console.log('Raw non-members from API:', nonMembersList);
        
        // Set current users (users already in the group) - make a deep copy
        currentGroupUsers = JSON.parse(JSON.stringify(groupUsersList));
        
        // Set available users (users who are not members of the group) - make a deep copy
        availableGroupUsers = JSON.parse(JSON.stringify(nonMembersList));
        
        console.log('Current group users (after processing):', currentGroupUsers);
        console.log('Available group users (after processing):', availableGroupUsers);
        
        displayAvailableUsers();
        displaySelectedUsers();
    } catch (error) {
        console.error('Error loading group users:', error);
        const errorMessage = error.message || 'Failed to load group users';
        showToast(`Failed to load group users: ${errorMessage}`, 'error');
    }
}

function displayAvailableUsers() {
    const container = document.getElementById('availableUsersList');
    
    if (!availableGroupUsers || availableGroupUsers.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>No available users</p></div>';
        return;
    }
    
    container.innerHTML = availableGroupUsers.map(user => `
        <div class="role-item" onclick="addUserToGroup('${user.userId}')">
            <div class="role-info">
                <strong>${user.firstName} ${user.lastName}</strong>
                <small>${user.username}</small>
            </div>
            <button class="btn btn-sm btn-primary" onclick="event.stopPropagation(); addUserToGroup('${user.userId}')">
                <i class="fas fa-plus"></i> Add
            </button>
        </div>
    `).join('');
}

function displaySelectedUsers() {
    const container = document.getElementById('selectedUsersList');
    
    if (!currentGroupUsers || currentGroupUsers.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>No users assigned</p></div>';
        return;
    }
    
    container.innerHTML = currentGroupUsers.map(user => `
        <div class="role-item selected">
            <div class="role-info">
                <strong>${user.firstName} ${user.lastName}</strong>
                <small>${user.username}</small>
            </div>
            <button class="btn btn-sm btn-danger" onclick="removeUserFromGroup('${user.userId}')">
                <i class="fas fa-minus"></i> Remove
            </button>
                </div>
            `).join('');
}

function addUserToGroup(userId) {
    console.log('addUserToGroup called with userId:', userId);
    console.log('Available users before:', availableGroupUsers);
    console.log('Current users before:', currentGroupUsers);
    
    const user = availableGroupUsers.find(u => u.userId === userId);
    if (!user) {
        console.log('User not found in available users');
        return;
    }
    
    console.log('Found user to add:', user);
    
    // Remove from available
    availableGroupUsers = availableGroupUsers.filter(u => u.userId !== userId);
    
    // Add to current
    currentGroupUsers.push(user);
    
    console.log('Available users after:', availableGroupUsers);
    console.log('Current users after:', currentGroupUsers);
    
    // Update display
    displayAvailableUsers();
    displaySelectedUsers();
}

function removeUserFromGroup(userId) {
    console.log('removeUserFromGroup called with userId:', userId);
    console.log('Current users before:', currentGroupUsers);
    console.log('Available users before:', availableGroupUsers);
    
    const user = currentGroupUsers.find(u => u.userId === userId);
    if (!user) {
        console.log('User not found in current users');
        return;
    }
    
    console.log('Found user to remove:', user);
    
    // Remove from current
    currentGroupUsers = currentGroupUsers.filter(u => u.userId !== userId);
    
    // Add back to available
    availableGroupUsers.push(user);
    
    console.log('Current users after:', currentGroupUsers);
    console.log('Available users after:', availableGroupUsers);
    
    // Update display
    displayAvailableUsers();
    displaySelectedUsers();
}

async function saveGroupUsersManagement() {
    try {
        const groupId = document.getElementById('groupUserManagementGroupId').value;
        const orgId = document.getElementById('currentOrgSelect').value;
        
        if (!groupId || !orgId) {
            showToast('Please select an organization first', 'error');
        return;
    }
    
        console.log('Saving users for group:', groupId, 'Users:', currentGroupUsers);
        
        // Get current users in the group to determine what needs to be added/removed
        const currentGroupUsersResponse = await apiCall(`/api/orgs/${orgId}/groups/${groupId}/members`);
        const currentGroupUsersInDB = currentGroupUsersResponse.content || currentGroupUsersResponse || [];
        
        console.log('Current users in DB:', currentGroupUsersInDB);
        console.log('Current users in UI:', currentGroupUsers);
        
        const currentUserIds = currentGroupUsersInDB.map(u => u.userId);
        const newUserIds = currentGroupUsers.map(u => u.userId);
        
        console.log('Current user IDs in DB:', currentUserIds);
        console.log('New user IDs in UI:', newUserIds);
        
        // Find users to add
        const usersToAdd = newUserIds.filter(id => !currentUserIds.includes(id));
        
        // Find users to remove
        const usersToRemove = currentUserIds.filter(id => !newUserIds.includes(id));
        
        console.log('Users to add:', usersToAdd);
        console.log('Users to remove:', usersToRemove);
        
        // Add new users using bulk API
        if (usersToAdd.length > 0) {
            console.log('Calling bulk-assign-members with userIds:', usersToAdd);
            await apiCall(`/api/orgs/${orgId}/groups/${groupId}/bulk-assign-members`, {
                method: 'POST',
            body: JSON.stringify({
                    userIds: [...new Set(usersToAdd)] // Convert to Set to remove duplicates
            })
        });
            console.log('Bulk assign completed successfully');
        }
        
        // Remove users using bulk API
        if (usersToRemove.length > 0) {
            console.log('Calling bulk-unassign-members with userIds:', usersToRemove);
            await apiCall(`/api/orgs/${orgId}/groups/${groupId}/bulk-unassign-members`, {
                method: 'POST',
                body: JSON.stringify({
                    userIds: [...new Set(usersToRemove)] // Convert to Set to remove duplicates
                })
            });
            console.log('Bulk unassign completed successfully');
        }
        
        showToast('Group users updated successfully', 'success');
        closeModal('groupUserManagementModal');
        
        // Refresh the groups list to show updated user counts
        if (orgId) {
            loadGroupsByOrg(orgId);
        }
        
    } catch (error) {
        console.error('Group users save error:', error);
        const errorMessage = error.message || 'Failed to save group users';
        showToast(`Failed to save group users: ${errorMessage}`, 'error');
    }
}

// Group Resource Management Functions
let currentGroupGateways = [];
let availableGroupGateways = [];
let currentGroupContents = [];
let availableGroupContents = [];

// Tab switching functions
function switchTab(tabId) {
    // Hide all tab contents
    document.querySelectorAll('.tab-content').forEach(content => {
        content.classList.remove('active');
    });
    
    // Remove active class from all tab buttons
    document.querySelectorAll('.tab-button').forEach(button => {
        button.classList.remove('active');
    });
    
    // Show selected tab content
    document.getElementById(tabId).classList.add('active');
    
    // Add active class to clicked button
    const clickedButton = event.target;
    if (clickedButton) {
        clickedButton.classList.add('active');
    }
}

function switchManageTab(tabId) {
    // Hide all tab contents
    document.querySelectorAll('.tab-content').forEach(content => {
        content.classList.remove('active');
    });
    
    // Remove active class from all tab buttons
    document.querySelectorAll('.tab-button').forEach(button => {
        button.classList.remove('active');
    });
    
    // Show selected tab content
    document.getElementById(tabId).classList.add('active');
    
    // Add active class to clicked button
    const clickedButton = event.target;
    if (clickedButton) {
        clickedButton.classList.add('active');
    }
}



// Test function to check if functions are being defined
window.testFunction = function() {
    alert('Test function is available!');
};

// Debug: Check if functions are being defined
console.log('Defining functions in global scope...');

// This function is now defined in the global scope at the beginning of the file

// This function is now defined in the global scope at the beginning of the file

// This function is now defined in the global scope at the beginning of the file

// This function is now defined in the global scope at the beginning of the file

// These functions are now defined in the global scope at the beginning of the file

function selectAllContentsForGroup() {
    currentGroupResourceSelections.contents.useAll = true;
    currentGroupResourceSelections.contents.ids.clear();
    showToast('All contents from organization will be linked to this group', 'info');
}

// saveGroupResourceManagement function (duplicate removed - defined at top of file)


// Update Resource Permission Level Function
async function updateResourcePermission(groupId, resourceType, newPermissionLevel) {
    const orgId = document.getElementById('currentOrgSelect').value;
    if (!orgId) {
        showToast('Please select an organization first', 'warning');
        return;
    }
    
    try {
        await apiCall(`/api/orgs/${orgId}/groups/custom/${groupId}/update-resource-permission`, {
            method: 'PUT',
            body: JSON.stringify({
                resourceType: resourceType,
                newPermissionLevel: newPermissionLevel
            })
        });
        
        showToast('Resource permission updated successfully', 'success');
        // Refresh the group resources view if modal is open
        if (document.getElementById('groupManageResourcesModal') && document.getElementById('groupManageResourcesModal').style.display === 'block') {
            loadGatewaysForManageModal(groupId);
            loadContentsForManageModal(groupId);
        }
    } catch (error) {
        console.error('Error updating resource permission:', error);
        showToast('Failed to update resource permission', 'error');
    }
}

// User-Group Management Functions
async function showAddUserToGroupModal(userId, orgId, orgName) {
    try {
        // Load groups for the specific organization
        const groupsData = await apiCall(`/api/orgs/${orgId}/groups`);
        
        const groupSelect = document.getElementById('addUserToGroupGroupId');
        
        // Populate group dropdown
        groupSelect.innerHTML = '<option value="">Select Group</option>';
        groupsData.forEach(group => {
            groupSelect.innerHTML += `<option value="${group.id}">${group.name} - ${group.description || 'No description'}</option>`;
        });
        
        // Set user and organization (readonly)
        document.getElementById('addUserToGroupUserId').value = userId;
        document.getElementById('addUserToGroupOrgId').value = `${orgName} (${orgId})`;
        
        showModal('addUserToGroupModal');
    } catch (error) {
        showToast('Failed to load groups for organization', 'error');
    }
}

// Old addUserToGroup function removed - replaced with new addUserToGroup(userId) function

async function showAddUserToGroupModalGlobal() {
    try {
        // Load users and organizations for the dropdowns
        let usersData;
        try {
            usersData = await apiCall('/api/portal/users');
        } catch (error) {
            console.log('Portal users endpoint failed, using fallback:', error);
            usersData = await apiCall('/api/orgs/68be97880711c6111c92c24d/users');
        }
        
        const orgsData = await apiCall('/api/orgs');
        
        const userSelect = document.getElementById('addUserToGroupUserId');
        const orgSelect = document.getElementById('addUserToGroupOrgId');
        
        // Populate user dropdown
        userSelect.innerHTML = '<option value="">Select User</option>';
        usersData.forEach(user => {
            userSelect.innerHTML += `<option value="${user.id}">${user.firstName} ${user.lastName} (${user.username})</option>`;
        });
        
        // Populate organization dropdown
        orgSelect.innerHTML = '<option value="">Select Organization</option>';
        orgsData.forEach(org => {
            orgSelect.innerHTML += `<option value="${org.id}">${org.displayName || org.name}</option>`;
        });
        
        // Make fields editable for global modal
        userSelect.readOnly = false;
        orgSelect.readOnly = false;
        
        // Add event listener for organization selection change
        orgSelect.onchange = async function() {
            const groupSelect = document.getElementById('addUserToGroupGroupId');
            groupSelect.innerHTML = '<option value="">Select Group</option>';
            
            if (this.value) {
                try {
                    const groupsData = await apiCall(`/api/orgs/${this.value}/groups`);
                    groupsData.forEach(group => {
                        groupSelect.innerHTML += `<option value="${group.id}">${group.name} - ${group.description || 'No description'}</option>`;
                    });
                } catch (error) {
                    showToast('Failed to load groups for organization', 'error');
                }
            }
        };
        
        showModal('addUserToGroupModal');
    } catch (error) {
        const errorMessage = error.message || 'Failed to load data for modal';
        showToast(errorMessage, 'error');
    }
}

// Role Functions
async function loadRoles() {
    try {
        // Load roles for all organizations - this will need to be updated based on available orgs
        if (organizations && organizations.length > 0) {
            const allRoles = [];
            for (const org of organizations) {
                try {
                    const data = await apiCall(`/api/orgs/${org.id}/roles`);
                    const orgRoles = data.content || data;
                    allRoles.push(...orgRoles.map(role => ({ ...role, orgName: org.name })));
                } catch (error) {
                    console.error(`Failed to load roles for org ${org.id}:`, error);
                }
            }
            roles = allRoles;
            await displayRoles(allRoles);
        } else {
            showToast('No organizations available to load roles', 'warning');
        }
    } catch (error) {
        const errorMessage = error.message || 'Failed to load roles';
        showToast(errorMessage, 'error');
    }
}

async function loadRolesByOrg(orgId) {
    try {
        const data = await apiCall(`/api/orgs/${orgId}/roles`);
        roles = data.content || data;
        await displayRoles(roles);
    } catch (error) {
        const errorMessage = error.message || 'Failed to load roles';
        showToast(errorMessage, 'error');
    }
}


function displayRoles(roleList) {
    const container = document.getElementById('rolesList');
    
    if (!roleList || roleList.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-user-tag"></i>
                <h3>No Roles Found</h3>
                <p>Create your first role to get started.</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = roleList.map(role => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">
                    ${role.name}
                    ${role.isCustomRole ? '<span class="badge badge-secondary">Custom</span>' : '<span class="badge badge-primary">Default</span>'}
                </div>
                <div class="data-card-actions">
                    ${role.isCustomRole ? `
                        <button class="btn btn-secondary" onclick="editRole('${role.id}')">
                            <i class="fas fa-edit"></i> Edit
                        </button>
                        <button class="btn btn-danger" onclick="deleteRole('${role.id}')">
                            <i class="fas fa-trash"></i> Delete
                        </button>
                    ` : `
                        <span class="text-muted">Default roles cannot be modified</span>
                    `}
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${role.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Permissions:</span>
                    <span class="data-value">
                        ${role.permissions && (Array.isArray(role.permissions) ? role.permissions.length > 0 : role.permissions.size > 0) ? 
                            (Array.isArray(role.permissions) ? role.permissions : Array.from(role.permissions)).map(permission => `<span class="permission-badge">${permission}</span>`).join(' ') : 
                            '<span class="text-muted">No permissions assigned</span>'
                        }
                    </span>
                </div>
            </div>
        </div>
    `).join('');
}

async function showCreateRoleModal() {
    document.getElementById('roleModalTitle').textContent = 'Create Role';
    currentEditingId = null;
    
    // Reset form
    document.getElementById('roleName').value = '';
    document.getElementById('roleDescription').value = '';
    
    // Load permissions
    await loadPermissionsForRoleModal();
    
    showModal('roleModal');
}

async function saveRole() {
    const name = document.getElementById('roleName').value;
    const description = document.getElementById('roleDescription').value;
    const selectedPermissions = getSelectedPermissions();
    
    if (!name) {
        showToast('Role name is required', 'error');
        return;
    }
    
    // Validate role name format (3-50 characters, letters, numbers, underscores, spaces only)
    const nameRegex = /^[a-zA-Z0-9_\s]{3,50}$/;
    if (!nameRegex.test(name)) {
        showToast('Role name must be 3-50 characters long and contain only letters, numbers, underscores, and spaces', 'error');
        return;
    }
    
    if (!currentOrgId) {
        showToast('Please select an organization first', 'error');
        return;
    }
    
    if (!currentUserId) {
        showToast('Please select a user first', 'error');
        return;
    }
    
    if (selectedPermissions.length === 0) {
        showToast('At least one permission is required', 'error');
        return;
    }
    
    // Validate description length (max 200 characters)
    if (description && description.length > 200) {
        showToast('Description must not exceed 200 characters', 'error');
        return;
    }
    
    const roleData = {
        name: name,
        description: description,
        permissions: selectedPermissions
    };
    
    try {
        console.log('Creating role with data:', roleData);
        console.log('Current org ID:', currentOrgId);
        console.log('Current user ID:', currentUserId);
        
        if (currentEditingId) {
            await apiCall(`/api/orgs/${currentOrgId}/roles/custom/${currentEditingId}`, {
                method: 'PUT',
                body: JSON.stringify(roleData)
            });
            showToast('Role updated successfully', 'success');
        } else {
            await apiCall(`/api/orgs/${currentOrgId}/roles/custom`, {
                method: 'POST',
                body: JSON.stringify(roleData)
            });
            showToast('Role created successfully', 'success');
        }
        
        closeModal('roleModal');
        loadRolesByOrg(currentOrgId);
    } catch (error) {
        console.error('Role creation/update error:', error);
        const errorMessage = error.message || 'Failed to save role';
        showToast(`Failed to save role: ${errorMessage}`, 'error');
    }
}

async function editRole(id) {
    const role = roles.find(r => r.id === id);
    if (!role) return;
    
    // Only allow editing custom roles
    if (!role.isCustomRole) {
        showToast('Default roles cannot be edited', 'error');
        return;
    }
    
    currentEditingId = id;
    document.getElementById('roleModalTitle').textContent = 'Edit Role';
    document.getElementById('roleName').value = role.name;
    document.getElementById('roleDescription').value = role.description || '';
    
    // Load permissions and pre-select current role permissions
    const rolePermissions = role.permissions ? (Array.isArray(role.permissions) ? role.permissions : Array.from(role.permissions)) : [];
    await loadPermissionsForRoleModal(rolePermissions);
    
    showModal('roleModal');
}

async function deleteRole(id) {
    const role = roles.find(r => r.id === id);
    if (!role) return;
    
    // Only allow deleting custom roles
    if (!role.isCustomRole) {
        showToast('Default roles cannot be deleted', 'error');
        return;
    }
    
    if (!confirm('Are you sure you want to delete this role?')) return;
    
    try {
        await apiCall(`/api/orgs/${currentOrgId}/roles/custom/${id}`, { method: 'DELETE' });
        showToast('Role deleted successfully', 'success');
        loadRolesByOrg(currentOrgId);
    } catch (error) {
        showToast('Failed to delete role', 'error');
    }
}

// Helper functions for role permissions
async function loadPermissionsForRoleModal(selectedPermissions = []) {
    const container = document.getElementById('rolePermissionsContainer');
    container.innerHTML = '<div class="permissions-loading">Loading permissions...</div>';
    
    try {
        const data = await apiCall('/api/portal/permissions');
        const permissionsList = data.content || data;
        
        if (!permissionsList || permissionsList.length === 0) {
            container.innerHTML = '<div class="permissions-loading">No permissions available</div>';
            return;
        }
        
        container.innerHTML = permissionsList.map(permission => `
            <div class="permission-checkbox">
                <input type="checkbox" 
                       id="permission_${permission.id}" 
                       value="${permission.name}"
                       ${selectedPermissions.includes(permission.name) ? 'checked' : ''}>
                <label for="permission_${permission.id}">
                    ${permission.name}
                    ${permission.description ? `<br><small class="text-muted">${permission.description}</small>` : ''}
                </label>
            </div>
        `).join('');
    } catch (error) {
        console.error('Failed to load permissions:', error);
        container.innerHTML = '<div class="permissions-loading">Failed to load permissions</div>';
    }
}

function getSelectedPermissions() {
    const checkboxes = document.querySelectorAll('#rolePermissionsContainer input[type="checkbox"]:checked');
    return Array.from(checkboxes).map(checkbox => checkbox.value);
}

// Group Functions

async function loadGroupsByOrg(orgId) {
    try {
        const data = await apiCall(`/api/orgs/${orgId}/groups`);
        groups = data.content || data;
        await displayGroups(groups);
    } catch (error) {
        const errorMessage = error.message || 'Failed to load groups';
        showToast(errorMessage, 'error');
    }
}


async function displayGroups(groupList) {
    const container = document.getElementById('groupsList');
    
    // Debug logging to see what data we're receiving
    console.log('Groups data received (displayGroups):', groupList);
    groupList.forEach((group, index) => {
        console.log(`Group ${index + 1}:`, {
            name: group.name,
            id: group.id,
            defaultGroup: group.defaultGroup,
            type: typeof group.defaultGroup
        });
    });
    
    if (!groupList || groupList.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-layer-group"></i>
                <h3>No Groups Found</h3>
                <p>Create your first group to get started.</p>
            </div>
        `;
        return;
    }
    
    // Use groups directly without resource set mapping
    
    container.innerHTML = groupList.map(group => `
        <div class="data-card ${group.defaultGroup ? 'default-group' : ''}">
            <div class="data-card-header">
                <div class="data-card-title">
                    ${group.name}
                    ${group.defaultGroup ? '<span class="default-badge"><i class="fas fa-shield-alt"></i> Default</span>' : ''}
                </div>
                <div class="data-card-actions">
                    ${group.defaultGroup ? 
                        '<button class="btn btn-secondary" disabled title="Default groups cannot be edited"><i class="fas fa-edit"></i> Edit</button>' :
                        `<button class="btn btn-secondary" onclick="editGroup('${group.id}')"><i class="fas fa-edit"></i> Edit</button>`
                    }
                    ${group.defaultGroup ? 
                        '<button class="btn btn-danger" disabled title="Default groups cannot be deleted"><i class="fas fa-trash"></i> Delete</button>' :
                        `<button class="btn btn-danger" onclick="deleteGroup('${group.id}')"><i class="fas fa-trash"></i> Delete</button>`
                    }
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${group.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Type:</span>
                    <span class="data-value">
                        ${group.defaultGroup ? 
                            '<span class="default-type"><i class="fas fa-shield-alt"></i> Default Group</span>' : 
                            '<span class="custom-type"><i class="fas fa-user-plus"></i> Custom Group</span>'
                        }
                    </span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${group.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Resource Access:</span>
                    <div class="data-value">
                        ${group.resourceAccesses && group.resourceAccesses.length > 0 ? 
                            group.resourceAccesses.map(access => `
                                <div class="resource-access-item">
                                    <span class="resource-selection ${(access.resourceSelectionType || 'UNKNOWN').toLowerCase()}">${access.resourceSelectionType || 'UNKNOWN'}</span>
                                    <span class="resource-type">${access.resourceType || 'Unknown'}</span>
                                    <span class="permission-level ${access.permissionLevel.toLowerCase()}">${access.permissionLevel}</span>
                                </div>
                            `).join('') : 
                            '<span class="text-muted">No resource access assigned</span>'
                        }
                    </div>
                </div>
                <div class="data-item">
                    <span class="data-label">Management Options:</span>
                    <div class="org-actions">
                        <button class="btn btn-sm btn-info" onclick="showGroupUserManagementModal('${group.id}', '${group.name}', 'Organization')">
                            <i class="fas fa-users"></i> Manage Users
                        </button>
                        ${(group.defaultGroup === true || group.defaultGroup === 'true') ? `
                            <button class="btn btn-sm btn-info" onclick="showViewResources('${group.id}', '${group.name}')">
                                <i class="fas fa-eye"></i> View Resources
                            </button>
                            <button class="btn btn-sm btn-info" onclick="showViewRoles('${group.id}', '${group.name}')">
                                <i class="fas fa-eye"></i> View Roles
                            </button>
                        ` : `
                            <button class="btn btn-sm btn-warning" onclick="showManageResources('${group.id}', '${group.name}')">
                                <i class="fas fa-cog"></i> Manage Resources
                            </button>
                            <button class="btn btn-sm btn-primary" onclick="showManageRoles('${group.id}', '${group.name}')">
                                <i class="fas fa-user-tag"></i> Manage Roles
                            </button>
                        `}
                    </div>
                </div>
            </div>
        </div>
    `).join('');
}

async function showCreateGroupModal() {
    currentEditingId = null;
    document.getElementById('groupModalTitle').textContent = 'Create Group';
    document.getElementById('groupName').value = '';
    document.getElementById('groupDescription').value = '';
    
    // Check if an organization is selected in the top dropdown
    const currentOrgId = document.getElementById('currentOrgSelect').value;
    if (!currentOrgId) {
        showToast('Please select an organization first', 'warning');
        return;
    }
    
    // Load roles for the current organization
    await loadRolesForGroupModal(currentOrgId);
    
    // Reset any previous selection summary
    const summary = document.getElementById('groupResourceSelectionSummary');
    if (summary) { summary.style.display = 'none'; summary.textContent = ''; }
    showModal('groupModal');
}

// Global variable to store selected roles for group creation
let selectedGroupRoles = [];

async function loadRolesForGroupModal(orgId) {
    try {
        console.log('Loading roles for organization:', orgId);
        const data = await apiCall(`/api/orgs/${orgId}/roles`);
        console.log('Roles API response:', data);
        const orgRoles = data.content || data;
        console.log('Organization roles:', orgRoles);
        
        if (!orgRoles || orgRoles.length === 0) {
            showToast('No roles found for this organization. Please create some roles first.', 'warning');
            return;
        }
        
        // Populate available roles
        const availableRolesContainer = document.getElementById('groupAvailableRoles');
        availableRolesContainer.innerHTML = orgRoles.map(role => `
            <div class="role-item" data-role-id="${role.id}" onclick="toggleRoleSelection('${role.id}', '${role.name.replace(/'/g, "\\'")}')">
                <div>
                    <div class="role-name">${role.name}</div>
                    <div class="role-description">${role.description || 'No description'}</div>
                </div>
            </div>
        `).join('');
        
        // Clear selected roles
        selectedGroupRoles = [];
        updateSelectedRolesDisplay();
        
        // Add search functionality
        const searchInput = document.getElementById('groupRoleSearch');
        searchInput.oninput = function() {
            const searchTerm = this.value.toLowerCase();
            const roleItems = availableRolesContainer.querySelectorAll('.role-item');
            roleItems.forEach(item => {
                const roleName = item.querySelector('.role-name').textContent.toLowerCase();
                const roleDesc = item.querySelector('.role-description').textContent.toLowerCase();
                if (roleName.includes(searchTerm) || roleDesc.includes(searchTerm)) {
                    item.style.display = 'block';
                } else {
                    item.style.display = 'none';
                }
            });
        };
        
    } catch (error) {
        console.error('Failed to load roles for group modal:', error);
        const errorMessage = error.message || 'Failed to load roles';
        showToast(`Failed to load roles: ${errorMessage}`, 'error');
    }
}

function toggleRoleSelection(roleId, roleName) {
    const roleItem = document.querySelector(`[data-role-id="${roleId}"]`);
    
    if (selectedGroupRoles.find(r => r.id === roleId)) {
        // Remove from selection
        selectedGroupRoles = selectedGroupRoles.filter(r => r.id !== roleId);
        roleItem.classList.remove('selected');
    } else {
        // Add to selection
        selectedGroupRoles.push({ id: roleId, name: roleName });
        roleItem.classList.add('selected');
    }
    
    updateSelectedRolesDisplay();
}

function updateSelectedRolesDisplay() {
    const selectedRolesContainer = document.getElementById('groupSelectedRoles');
    selectedRolesContainer.innerHTML = selectedGroupRoles.map(role => `
        <div class="selected-role-tag">
            ${role.name}
            <span class="remove-role" onclick="removeRoleFromSelection('${role.id}')">&times;</span>
        </div>
    `).join('');
}

function removeRoleFromSelection(roleId) {
    selectedGroupRoles = selectedGroupRoles.filter(r => r.id !== roleId);
    const roleItem = document.querySelector(`[data-role-id="${roleId}"]`);
    if (roleItem) {
        roleItem.classList.remove('selected');
    }
    updateSelectedRolesDisplay();
}

async function saveGroup() {
    const name = document.getElementById('groupName').value;
    const description = document.getElementById('groupDescription').value;
    const orgId = document.getElementById('currentOrgSelect').value;
    
    if (!name || !orgId) {
        showToast('Name and Organization selection are required', 'error');
        return;
    }
    
    if (selectedGroupRoles.length === 0) {
        showToast('At least one role is required', 'error');
        return;
    }
    
    const groupData = {
        name: name,
        description: description,
        roleIds: selectedGroupRoles.map(role => role.id)
    };
    
    try {
        console.log('Saving group with data:', groupData);
        console.log('Organization ID:', orgId);
        console.log('Selected roles:', selectedGroupRoles);
        
        if (currentEditingId) {
            console.log('Updating group:', currentEditingId);
            await apiCall(`/api/orgs/${orgId}/groups/custom/${currentEditingId}`, {
                method: 'PUT',
                body: JSON.stringify(groupData)
            });
            showToast('Group updated successfully', 'success');
        } else {
            console.log('Creating new group');
            // Create the group first
            const created = await apiCall(`/api/orgs/${orgId}/groups/custom`, {
                method: 'POST',
                body: JSON.stringify(groupData)
            });
            console.log('Group created successfully:', created);
            showToast('Group created successfully. You can now manage resources for this group.', 'success');
        }
        
        closeModal('groupModal');
        const currentOrgId = document.getElementById('currentOrgSelect').value;
        if (currentOrgId) {
            loadGroupsByOrg(currentOrgId);
        }
    } catch (error) {
        console.error('Group save error:', error);
        const errorMessage = error.message || 'Failed to save group';
        showToast(`Failed to save group: ${errorMessage}`, 'error');
    }
}

// Helper: populate any org dropdown with all organizations
async function populateOrganizationsDropdown(selectId) {
    try {
        if (!organizations || organizations.length === 0) {
            organizations = await apiCall('/api/orgs');
        }
        const sel = document.getElementById(selectId);
        if (!sel) return;
        sel.innerHTML = '<option value="">Select Organization</option>' +
            organizations.map(o => `<option value="${o.id}">${o.displayName || o.name}</option>`).join('');
    } catch (e) {
        console.warn('Failed to populate org dropdown', e);
    }
}

// State for create-group resource selections
let tempGroupGatewaySelections = { ids: new Set(), permission: 'NONE' };
let tempGroupContentSelections = { ids: new Set(), permission: 'NONE' };

// State for group resource management
let currentGroupResourceSelections = { 
    gateways: { ids: new Set(), permission: 'NONE', useAll: false },
    contents: { ids: new Set(), permission: 'NONE', useAll: false }
};

// Legacy function - kept for backward compatibility but no longer used
function openGroupResourceSelection() {
    showToast('Resource selection is now done after group creation', 'info');
}

async function loadGatewaysForGroupModal(orgId) {
    try {
        const data = await apiCall(`/gateways/orgs?orgIds=${orgId}`);
        const container = document.getElementById('groupGatewayList');
        container.innerHTML = data.map(g => `
            <label class="checkbox-item">
                <input type="checkbox" value="${g.id}" ${tempGroupGatewaySelections.ids.has(g.id)?'checked':''} onchange="toggleGatewaySelection(this)"> ${g.name}
            </label>
        `).join('');
    } catch (e) {
        showToast('Failed to load gateways', 'error');
    }
}

async function loadContentsForGroupModal(orgId) {
    try {
        const data = await apiCall(`/contents/org/${orgId}`);
        const container = document.getElementById('groupContentList');
        container.innerHTML = data.map(c => `
            <label class="checkbox-item">
                <input type="checkbox" value="${c.id}" ${tempGroupContentSelections.ids.has(c.id)?'checked':''} onchange="toggleContentSelection(this)"> ${c.name}
            </label>
        `).join('');
    } catch (e) {
        showToast('Failed to load contents', 'error');
    }
}

function toggleGatewaySelection(cb) {
    if (cb.checked) tempGroupGatewaySelections.ids.add(cb.value); else tempGroupGatewaySelections.ids.delete(cb.value);
}
function toggleContentSelection(cb) {
    if (cb.checked) tempGroupContentSelections.ids.add(cb.value); else tempGroupContentSelections.ids.delete(cb.value);
}

function clearGroupResourceSelection() {
    tempGroupGatewaySelections = { ids: new Set(), permission: 'NONE' };
    tempGroupContentSelections = { ids: new Set(), permission: 'NONE' };
    document.getElementById('groupGatewayPermission').value = 'NONE';
    document.getElementById('groupContentPermission').value = 'NONE';
    document.getElementById('groupResourceSelectionSummary').style.display = 'none';
    document.getElementById('groupResourceSelectionSummary').textContent = '';
}

function confirmGroupResourceSelection() {
    tempGroupGatewaySelections.permission = document.getElementById('groupGatewayPermission').value;
    tempGroupContentSelections.permission = document.getElementById('groupContentPermission').value;
    const gwCount = tempGroupGatewaySelections.ids.size;
    const ctCount = tempGroupContentSelections.ids.size;
    const summary = document.getElementById('groupResourceSelectionSummary');
    summary.style.display = 'block';
    summary.textContent = `Gateways: ${gwCount} (${tempGroupGatewaySelections.permission}), Contents: ${ctCount} (${tempGroupContentSelections.permission})`;
    closeModal('groupResourceSelectModal');
}

// After group creation, create two SELECTED resource sets and attach access
async function attachSelectedResourcesToGroup(group) {
    const orgId = group.orgId;
    // Build and create resource sets if there are selections
    const tasks = [];
    if (tempGroupGatewaySelections.ids.size > 0 && tempGroupGatewaySelections.permission !== 'NONE') {
        tasks.push(createSelectedResourceSet(orgId, `GW-Set-${group.name}-${Date.now()}`, 'GATEWAY', Array.from(tempGroupGatewaySelections.ids))
            .then(rs => addResourceAccessToGroupInternal(group.id, rs.id, tempGroupGatewaySelections.permission)));
    }
    if (tempGroupContentSelections.ids.size > 0 && tempGroupContentSelections.permission !== 'NONE') {
        tasks.push(createSelectedResourceSet(orgId, `CT-Set-${group.name}-${Date.now()}`, 'DIGITAL_CONTENT', Array.from(tempGroupContentSelections.ids))
            .then(rs => addResourceAccessToGroupInternal(group.id, rs.id, tempGroupContentSelections.permission)));
    }
    await Promise.all(tasks);
    // Clear temp state after use
    clearGroupResourceSelection();
}



async function editGroup(id) {
    const group = groups.find(g => g.id === id);
    if (!group) return;
    
    // Check if this is a default group
    if (group.defaultGroup) {
        showToast('Default groups cannot be edited. Only users can be added/removed from default groups.', 'error');
        return;
    }
    
    currentEditingId = id;
    document.getElementById('groupModalTitle').textContent = 'Edit Group';
    document.getElementById('groupName').value = group.name;
    document.getElementById('groupDescription').value = group.description || '';
    document.getElementById('groupIsDefault').checked = group.defaultGroup || false;
    
    // Load roles and populate selected roles for editing
    await loadRolesForGroupModal(group.orgId);
    
    // Populate selected roles from the group's roleIds
    if (group.roleIds && group.roleIds.length > 0) {
        selectedGroupRoles = group.roleIds.map(roleId => {
            const role = roles.find(r => r.id === roleId);
            return role ? { id: roleId, name: role.name } : { id: roleId, name: 'Unknown Role' };
        });
        updateSelectedRolesDisplay();
        
        // Mark roles as selected in the UI
        selectedGroupRoles.forEach(role => {
            const roleItem = document.querySelector(`[data-role-id="${role.id}"]`);
            if (roleItem) {
                roleItem.classList.add('selected');
            }
        });
    }
    
    showModal('groupModal');
}

async function deleteGroup(id) {
    const group = groups.find(g => g.id === id);
    if (!group) return;
    
    // Check if this is a default group
    if (group.defaultGroup) {
        showToast('Default groups cannot be deleted. Only users can be added/removed from default groups.', 'error');
        return;
    }
    
    if (!confirm('Are you sure you want to delete this group?')) return;
    
    try {
        const group = groups.find(g => g.id === id);
        if (!group) return;
        
        await apiCall(`/api/orgs/${group.orgId}/groups/custom/${id}`, { method: 'DELETE' });
        showToast('Group deleted successfully', 'success');
        const orgId = document.getElementById('currentOrgSelect').value;
        if (orgId) {
            loadGroupsByOrg(orgId);
        }
    } catch (error) {
        if (error.message && error.message.includes('Cannot delete default groups')) {
            showToast('Default groups cannot be deleted. Only users can be added/removed from default groups.', 'error');
        } else {
            const errorMessage = error.message || 'Failed to delete group';
            showToast(errorMessage, 'error');
        }
    }
}

// Permission Functions
async function loadPermissions() {
    try {
        const data = await apiCall('/api/portal/permissions');
        permissions = data.content || data;
        displayPermissions(permissions);
    } catch (error) {
        const errorMessage = error.message || 'Failed to load permissions';
        showToast(errorMessage, 'error');
    }
}

function displayPermissions(permissionList) {
    const container = document.getElementById('permissionsList');
    if (!container) return;
    
    if (!permissionList || permissionList.length === 0) {
        container.innerHTML = '<div class="no-data">No permissions found</div>';
        return;
    }
    
    container.innerHTML = permissionList.map(permission => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${permission.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-sm btn-secondary" onclick="editPermission('${permission.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-sm btn-danger" onclick="deletePermission('${permission.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-body">
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${permission.description || 'No description'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">ID:</span>
                    <span class="data-value">${permission.id}</span>
                </div>
            </div>
        </div>
    `).join('');
}

function showCreatePermissionModal() {
    document.getElementById('permissionModalTitle').textContent = 'Create Permission';
    showModal('permissionModal');
}

async function savePermission() {
    const name = document.getElementById('permissionName').value;
    const description = document.getElementById('permissionDescription').value;
    
    if (!name) {
        showToast('Name is required', 'error');
        return;
    }
    
    const permissionData = {
        name: name,
        description: description
    };
    
    try {
        if (currentEditingId) {
            await apiCall(`/api/portal/permissions/${currentEditingId}`, {
                method: 'PUT',
                body: JSON.stringify(permissionData)
            });
            showToast('Permission updated successfully', 'success');
        } else {
            await apiCall('/api/portal/permissions', {
                method: 'POST',
                body: JSON.stringify(permissionData)
            });
            showToast('Permission created successfully', 'success');
        }
        
        closeModal('permissionModal');
        loadPermissions();
    } catch (error) {
        const errorMessage = error.message || 'Failed to save permission';
        showToast(errorMessage, 'error');
    }
}

async function editPermission(id) {
    const permission = permissions.find(p => p.id === id);
    if (!permission) return;
    
    currentEditingId = id;
    document.getElementById('permissionModalTitle').textContent = 'Edit Permission';
    document.getElementById('permissionName').value = permission.name;
    document.getElementById('permissionDescription').value = permission.description || '';
    showModal('permissionModal');
}

async function deletePermission(id) {
    if (!confirm('Are you sure you want to delete this permission?')) return;
    
    try {
        await apiCall(`/api/portal/permissions/${id}`, { method: 'DELETE' });
        showToast('Permission deleted successfully', 'success');
        loadPermissions();
    } catch (error) {
        const errorMessage = error.message || 'Failed to delete permission';
        showToast(errorMessage, 'error');
    }
}

// Resource Set Functions





// loadUserGateways function removed - using loadGatewaysByOrg with top org selector

// Gateway Functions
async function loadAllGateways() {
    if (!currentUserId) {
        const container = document.getElementById('gatewaysList');
        if (container) {
            container.innerHTML = `
                <div class="empty-state">
                    <i class="fas fa-user-lock"></i>
                    <h3>User Selection Required</h3>
                    <p>Please select a user from the dropdown above to view gateways they have access to.</p>
                </div>
            `;
        }
        return;
    }
    
    try {
        // Since there's no endpoint to get all gateways, we'll show an empty state
        gateways = [];
        await displayGateways([]);
        showToast('Please select an organization to view gateways', 'info');
    } catch (error) {
        console.error('Error loading all gateways:', error);
        const errorMessage = error.message || 'Failed to load gateways';
        showToast(errorMessage, 'error');
    }
}

async function loadGatewaysByOrg(orgId) {
    try {
        if (!currentUserId) {
            const container = document.getElementById('gatewaysList');
            if (container) {
                container.innerHTML = `
                    <div class="empty-state">
                        <i class="fas fa-user-lock"></i>
                        <h3>User Selection Required</h3>
                        <p>Please select a user from the dropdown above to view gateways they have access to.</p>
                    </div>
                `;
            }
            return;
        }
        
        const data = await apiCall(`/api/orgs/${orgId}/users/${currentUserId}/resources/gateways`);
        gateways = data.content || data;
        await displayGateways(gateways);
    } catch (error) {
        console.error('Error loading gateways:', error);
        const errorMessage = error.message || 'Failed to load gateways';
        showToast(errorMessage, 'error');
        
        // Show error in the gateways container
        const container = document.getElementById('gatewaysList');
        if (container) {
            container.innerHTML = `
                <div class="empty-state">
                    <i class="fas fa-exclamation-triangle"></i>
                    <h3>Error Loading Gateways</h3>
                    <p>${errorMessage}</p>
                </div>
            `;
        }
    }
}

async function displayGateways(gatewayList) {
    const container = document.getElementById('gatewaysList');
    
    if (!gatewayList || gatewayList.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-network-wired"></i>
                <h3>No Gateways Found</h3>
                <p>Create your first gateway to get started.</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = gatewayList.map(gateway => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${gateway.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editGateway('${gateway.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteGateway('${gateway.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">ID:</span>
                    <span class="data-value">${gateway.id}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${gateway.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">URL:</span>
                    <span class="data-value">${gateway.url}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${gateway.description || 'N/A'}</span>
                </div>
            </div>
        </div>
    `).join('');
}

async function showCreateGatewayModal() {
    if (!currentUserId) {
        showToast('Please select a user before creating a gateway', 'error');
        return;
    }
    
    if (!currentOrgId) {
        showToast('Please select an organization before creating a gateway', 'error');
            return;
        }
        
    // Reset form
    document.getElementById('gatewayName').value = '';
    document.getElementById('gatewayDescription').value = '';
    document.getElementById('gatewayUrl').value = '';
        
        document.getElementById('gatewayModalTitle').textContent = 'Create Gateway';
        showModal('gatewayModal');
}

async function saveGateway() {
    if (!currentUserId) {
        showToast('Please select a user before creating a gateway', 'error');
        return;
    }
    
    const name = document.getElementById('gatewayName').value;
    const description = document.getElementById('gatewayDescription').value;
    const url = document.getElementById('gatewayUrl').value;
    const orgId = currentOrgId;
    
    if (!name || !url) {
        showToast('Name and URL are required', 'error');
        return;
    }
    
    // Organization ID is only required for creating new gateways
    if (!currentEditingId && !orgId) {
        showToast('Organization is required when creating new gateways', 'error');
        return;
    }
    
    const gatewayData = {
        name: name,
        description: description,
        url: url
    };
    
    // Only include orgId for new gateway creation
    if (!currentEditingId) {
        gatewayData.orgId = orgId;
    }
    
    console.log('Saving gateway with data:', gatewayData);
    console.log('Current user ID:', currentUserId);
    
    try {
        if (currentEditingId) {
            await apiCall(`/api/orgs/${orgId}/resources/gateways/${currentEditingId}`, {
                method: 'PUT',
                body: JSON.stringify(gatewayData)
            });
            showToast('Gateway updated successfully', 'success');
        } else {
            await apiCall(`/api/orgs/${orgId}/resources/gateways`, {
                method: 'POST',
                body: JSON.stringify(gatewayData)
            });
            showToast('Gateway created successfully', 'success');
        }
        
        closeModal('gatewayModal');
        if (currentOrgId) {
            loadGatewaysByOrg(currentOrgId);
        }
    } catch (error) {
        console.error('Gateway save error:', error);
        const errorMessage = error.message || 'Failed to save gateway';
        showToast(errorMessage, 'error');
    }
}

async function editGateway(id) {
    if (!currentUserId) {
        showToast('Please select a user before editing a gateway', 'error');
        return;
    }
    
    try {
        const gateway = gateways.find(g => g.id === id);
        if (!gateway) return;
        
        currentEditingId = id;
        document.getElementById('gatewayModalTitle').textContent = 'Edit Gateway';
        document.getElementById('gatewayName').value = gateway.name;
        document.getElementById('gatewayDescription').value = gateway.description || '';
        document.getElementById('gatewayUrl').value = gateway.url;
        
        // Organization field removed - using top organization selector
        

        
        showModal('gatewayModal');
    } catch (error) {
        const errorMessage = error.message || 'Failed to load gateway details';
        showToast(errorMessage, 'error');
    }
}

async function deleteGateway(id) {
    if (!currentUserId) {
        showToast('Please select a user before deleting a gateway', 'error');
        return;
    }
    
    if (!confirm('Are you sure you want to delete this gateway?')) return;
    
    try {
        await apiCall(`/api/orgs/${currentOrgId}/resources/gateways/${id}`, { method: 'DELETE' });
        showToast('Gateway deleted successfully', 'success');
        if (currentOrgId) {
            loadGatewaysByOrg(currentOrgId);
        }
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// loadUserContents function removed - using loadContentsByOrg with top org selector

// Content Functions
async function loadAllContents() {
    if (!currentUserId) {
        const container = document.getElementById('contentsList');
        if (container) {
            container.innerHTML = `
                <div class="empty-state">
                    <i class="fas fa-user-lock"></i>
                    <h3>User Selection Required</h3>
                    <p>Please select a user from the dropdown above to view digital contents they have access to.</p>
                </div>
            `;
        }
        return;
    }
    
    try {
        // Since there's no endpoint to get all contents, we'll show an empty state
        contents = [];
        await displayContents([]);
        showToast('Please select an organization to view digital contents', 'info');
    } catch (error) {
        console.error('Error loading all contents:', error);
        const errorMessage = error.message || 'Failed to load contents';
        showToast(errorMessage, 'error');
    }
}

async function loadContentsByOrg(orgId) {
    try {
        if (!currentUserId) {
            const container = document.getElementById('contentsList');
            if (container) {
                container.innerHTML = `
                    <div class="empty-state">
                        <i class="fas fa-user-lock"></i>
                        <h3>User Selection Required</h3>
                        <p>Please select a user from the dropdown above to view contents they have access to.</p>
                    </div>
                `;
            }
            return;
        }
        
        const data = await apiCall(`/api/orgs/${orgId}/users/${currentUserId}/resources/contents`);
        contents = data.content || data;
        await displayContents(contents);
    } catch (error) {
        console.error('Error loading contents:', error);
        const errorMessage = error.message || 'Failed to load contents';
        showToast(errorMessage, 'error');
        
        // Show error in the contents container
        const container = document.getElementById('contentsList');
        if (container) {
            container.innerHTML = `
                <div class="empty-state">
                    <i class="fas fa-exclamation-triangle"></i>
                    <h3>Error Loading Contents</h3>
                    <p>${errorMessage}</p>
                </div>
            `;
        }
    }
}

async function displayContents(contentList) {
    const container = document.getElementById('contentsList');
    
    if (!contentList || contentList.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-file-alt"></i>
                <h3>No Digital Contents Found</h3>
                <p>Create your first digital content to get started.</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = contentList.map(content => `
        <div class="data-card">
            <div class="data-card-header">
                <div class="data-card-title">${content.name}</div>
                <div class="data-card-actions">
                    <button class="btn btn-secondary" onclick="editContent('${content.id}')">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger" onclick="deleteContent('${content.id}')">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
            <div class="data-card-content">
                <div class="data-item">
                    <span class="data-label">ID:</span>
                    <span class="data-value">${content.id}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Name:</span>
                    <span class="data-value">${content.name}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Description:</span>
                    <span class="data-value">${content.description || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Content Type:</span>
                    <span class="data-value">${content.contentType || 'N/A'}</span>
                </div>
                <div class="data-item">
                    <span class="data-label">Visibility:</span>
                    <span class="data-value">${content.visibility || 'N/A'}</span>
                </div>
            </div>
        </div>
    `).join('');
}

async function showCreateContentModal() {
    if (!currentUserId) {
        showToast('Please select a user before creating content', 'error');
        return;
    }
    
    if (!currentOrgId) {
        showToast('Please select an organization before creating content', 'error');
        return;
    }
    
    document.getElementById('contentModalTitle').textContent = 'Create Digital Content';
    
    // Reset form
    document.getElementById('contentName').value = '';
    document.getElementById('contentDescription').value = '';
    document.getElementById('contentType').value = 'API'; // Set default to API
    document.getElementById('contentVisibility').value = 'INTERNAL'; // Set default to INTERNAL
    
    // Reset versions area
    const versionsDiv = document.getElementById('contentVersions');
    versionsDiv.innerHTML = '';
    addContentVersionRow();
    
    showModal('contentModal');
}

async function saveContent() {
    if (!currentUserId) {
        showToast('Please select a user before creating content', 'error');
        return;
    }
    
    const name = document.getElementById('contentName').value;
    const description = document.getElementById('contentDescription').value;
    const contentType = document.getElementById('contentType').value;
    const orgId = currentOrgId;
    const visibility = document.getElementById('contentVisibility').value;
    
    // Collect versions
    const versionRows = document.querySelectorAll('.content-version-row');
    const versions = Array.from(versionRows).map(row => ({
        version: row.querySelector('.version-input').value,
        description: row.querySelector('.version-desc-input').value,
        changeLog: row.querySelector('.version-changelog-input').value
    })).filter(v => v.version);
    
    if (!name || !contentType || !visibility) {
        showToast('Name, Content Type and Visibility are required', 'error');
        return;
    }
    
    // Organization ID is only required for creating new content
    if (!currentEditingId && !orgId) {
        showToast('Organization is required when creating new content', 'error');
        return;
    }
    
    const contentData = {
        name: name,
        description: description,
        contentType: contentType,
        versions: versions,
        visibility: visibility
    };
    
    // Only include orgId for new content creation
    if (!currentEditingId) {
        contentData.orgId = orgId;
    }
    
    try {
        if (currentEditingId) {
            await apiCall(`/api/orgs/${orgId}/resources/contents/${currentEditingId}`, {
                method: 'PUT',
                body: JSON.stringify(contentData)
            });
            showToast('Content updated successfully', 'success');
        } else {
            await apiCall(`/api/orgs/${orgId}/resources/contents`, {
                method: 'POST',
                body: JSON.stringify(contentData)
            });
            showToast('Content created successfully', 'success');
        }
        
        closeModal('contentModal');
        if (currentOrgId) {
            loadContentsByOrg(currentOrgId);
        }
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function editContent(id) {
    if (!currentUserId) {
        showToast('Please select a user before editing content', 'error');
        return;
    }
    
    try {
        const content = contents.find(c => c.id === id);
        if (!content) return;
        
        currentEditingId = id;
        document.getElementById('contentModalTitle').textContent = 'Edit Digital Content';
        document.getElementById('contentName').value = content.name || '';
        document.getElementById('contentDescription').value = content.description || '';
        document.getElementById('contentType').value = content.contentType || 'API';
        document.getElementById('contentVisibility').value = content.visibility || 'INTERNAL';
        
        // Populate versions
        const versionsDiv = document.getElementById('contentVersions');
        versionsDiv.innerHTML = '';
        (content.versions || []).forEach(v => {
            addContentVersionRow();
            const lastRow = versionsDiv.lastElementChild;
            lastRow.querySelector('.version-input').value = v.version || '';
            lastRow.querySelector('.version-desc-input').value = v.description || '';
            lastRow.querySelector('.version-changelog-input').value = v.changeLog || '';
        });
        if (!content.versions || content.versions.length === 0) {
            addContentVersionRow();
        }
        
        // Organization field removed - using top organization selector
        
        // Show the visibility field when editing
        const visibilityField = document.getElementById('contentVisibility').closest('.form-group');
        visibilityField.style.display = 'block';
        
        showModal('contentModal');
    } catch (error) {
        const errorMessage = error.message || 'Failed to load content details';
        showToast(errorMessage, 'error');
    }
}

async function deleteContent(id) {
    if (!currentUserId) {
        showToast('Please select a user before deleting content', 'error');
        return;
    }
    
    if (!confirm('Are you sure you want to delete this content?')) return;
    
    try {
        await apiCall(`/api/orgs/${currentOrgId}/resources/contents/${id}`, { method: 'DELETE' });
        showToast('Content deleted successfully', 'success');
        if (currentOrgId) {
            loadContentsByOrg(currentOrgId);
        }
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// Organization dropdown functions removed - using top org selector

// Load functions for different sections
function loadGroups() {
    const orgId = document.getElementById('currentOrgSelect').value;
    if (orgId) {
        loadGroupsByOrg(orgId);
    } else {
        showToast('Please select an organization first', 'warning');
    }
}




// loadGateways and loadContents functions removed - using top org selector

// User Compact Functions
async function loadUsersForCompactSelect() {
    try {
        const orgId = document.getElementById('currentOrgSelect').value;
        if (!orgId) {
            const select = document.getElementById('userCompactSelect');
            if (select) {
                select.innerHTML = '<option value="">Please select an organization first</option>';
            }
            return;
        }
        
        const data = await apiCall(`/api/orgs/${orgId}/users`);
        const users = data.content || data;
        
        const select = document.getElementById('userCompactSelect');
        if (select) {
            select.innerHTML = '<option value="">Choose a user...</option>';
            users.forEach(user => {
                const option = document.createElement('option');
                option.value = user.id;
                option.textContent = `${user.firstName} ${user.lastName} (${user.username})`;
                select.appendChild(option);
            });
            
            // Add change event listener to update currentUserId
            select.addEventListener('change', function() {
                currentUserId = this.value;
                console.log('User compact current user changed to:', currentUserId);
            });
        }
    } catch (error) {
        console.error('Failed to load users for compact select:', error);
        const errorMessage = error.message || 'Failed to load users';
        showToast(errorMessage, 'error');
        const select = document.getElementById('userCompactSelect');
        if (select) {
            select.innerHTML = '<option value="">Failed to load users</option>';
        }
    }
}


async function getUserCompact() {
    const userId = document.getElementById('userCompactSelect').value;
    const orgId = document.getElementById('currentOrgSelect').value;
    
    if (!userId) {
        showToast('Please select a user', 'error');
        return;
    }
    
    if (!orgId) {
        showToast('Please select an organization first', 'error');
        return;
    }
    
    // Set currentUserId for API calls
    currentUserId = userId;
    
    const resultContainer = document.getElementById('userCompactResult');
    resultContainer.innerHTML = '<div class="loading">Loading user compact information...</div>';
    
    try {
        const response = await apiCall(`/api/orgs/${orgId}/users/${userId}/user-compact`);
        lastUserCompactResponse = response; // Store the response for JSON view
        displayUserCompactResults([{ orgId, data: response }]);
        document.getElementById('viewJsonBtn').style.display = 'inline-block';
        
    } catch (error) {
        console.error('Error in getUserCompact:', error);
        const errorMessage = error.message || 'Failed to fetch user compact information';
        showToast(errorMessage, 'error');
        resultContainer.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-exclamation-triangle"></i>
                <h3>Error Loading User Compact Information</h3>
                <p>${errorMessage}</p>
            </div>
        `;
    }
}

function displayUserCompactResults(results) {
    const resultDiv = document.getElementById('userCompactResult');
    
    let html = `
        <h3><i class="fas fa-user-check"></i> User Compact Information</h3>
    `;
    
    results.forEach(({ orgId, data, error }) => {
        if (error) {
            html += `
                <div class="org-item">
                    <div class="org-header">
                        <span class="org-id">
                            <span class="org-name">Organization ${orgId}</span>
                        </span>
                        <span class="error-badge">
                            <i class="fas fa-exclamation-triangle"></i> Error
                        </span>
                    </div>
                    <div class="error-message">
                        <p>Failed to load user compact information: ${error}</p>
                    </div>
                </div>
            `;
        } else {
            html += `
                <div class="org-item">
                    <div class="org-header">
                        <span class="org-id">
                            <span class="org-name">${data.orgName || 'Unknown'}</span>
                            <span class="org-id-text">(${data.orgId})</span>
                        </span>
                        <span class="org-admin-badge ${data.orgAdmin}">
                            <i class="fas fa-user-cog"></i> Org Admin: ${data.orgAdmin ? 'Yes' : 'No'}
                        </span>
                    </div>
                    
                    <div class="user-info">
                        <h4>User: ${data.userId}</h4>
                        <div class="admin-status">
                            <span class="admin-badge ${data.portalSuperAdmin}">
                                <i class="fas fa-crown"></i> Portal Super Admin: ${data.portalSuperAdmin ? 'Yes' : 'No'}
                            </span>
                        </div>
                    </div>
                    
                    <div class="permissions-section">
                        <div class="section-title">
                            <i class="fas fa-key"></i> Permissions (${data.permissions.length})
                        </div>
                        <div class="permissions-list">
            `;
            
            if (data.permissions.length === 0) {
                html += '<span class="empty-message">No permissions assigned</span>';
            } else {
                data.permissions.forEach(permission => {
                    html += `<span class="permission-badge">${permission}</span>`;
                });
            }
            
            html += `
                        </div>
                    </div>
                    
                    <div class="resource-access-section">
                        <div class="section-title">
                            <i class="fas fa-database"></i> Resource Access (${data.resourceAccess.length})
                        </div>
                        <div class="resource-access-list">
            `;
            
            if (data.resourceAccess.length === 0) {
                html += '<span class="empty-message">No resource access assigned</span>';
            } else {
                data.resourceAccess.forEach(access => {
                    html += `
                        <div class="resource-access-item">
                            <span class="resource-type">Resource Type: ${access.resourceType || 'Unknown'}</span>
                            <br>
                            <span class="permission-level">Permission Level: ${access.permissionLevel}</span>
                        </div>
                    `;
                });
            }
            
            html += `
                        </div>
                    </div>
                </div>
            `;
        }
    });
    
    resultDiv.innerHTML = html;
}

function clearUserCompact() {
    document.getElementById('userCompactSelect').value = '';
    document.getElementById('userCompactResult').innerHTML = '';
    
    // Clear the stored response and hide the View JSON button
    lastUserCompactResponse = null;
    const viewJsonBtn = document.getElementById('viewJsonBtn');
    if (viewJsonBtn) {
        viewJsonBtn.style.display = 'none';
    }
}

// Global variable to store the last user compact response
let lastUserCompactResponse = null;

// Settings Functions
async function loadUsersForAdminSelect() {
    try {
        const data = await apiCall('/api/portal/users');
        const users = data.content || data;
        
        const select = document.getElementById('adminUserSelect');
        if (select) {
            select.innerHTML = '<option value="">Choose a user...</option>';
            users.forEach(user => {
                const option = document.createElement('option');
                option.value = user.id;
                option.textContent = `${user.firstName} ${user.lastName} (${user.username})`;
                select.appendChild(option);
            });
        }
    } catch (error) {
        console.error('Failed to load users for admin select:', error);
        const errorMessage = error.message || 'Failed to load users';
        showToast(errorMessage, 'error');
    }
}

async function loadAdminUsersList() {
    try {
        const data = await apiCall('/api/portal/users');
        const users = data.content || data;
        
        // Filter for super admin users only (we no longer have multiple admin levels)
        const superAdminUsers = users.filter(user => user.superAdmin);
        
        const container = document.getElementById('adminUsersList');
        if (superAdminUsers.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <i class="fas fa-user-shield"></i>
                    <h3>No Super Admin Users Found</h3>
                    <p>No users with super admin privileges found.</p>
                </div>
            `;
            return;
        }
        
        container.innerHTML = superAdminUsers.map(user => {
            const adminLevel = 'Super Admin';
            const badgeClass = 'super-admin';
            
            return `
                <div class="admin-user-item">
                    <div class="admin-user-info">
                        <div class="admin-user-name">${user.firstName} ${user.lastName}</div>
                        <div class="admin-user-email">${user.email} (${user.username})</div>
                    </div>
                    <span class="admin-level-badge ${badgeClass}">${adminLevel}</span>
                </div>
            `;
        }).join('');
    } catch (error) {
        console.error('Failed to load admin users list:', error);
        const errorMessage = error.message || 'Failed to load admin users';
        showToast(errorMessage, 'error');
    }
}

async function updateUserAdminLevel() {
    const userId = document.getElementById('adminUserSelect').value;
    const adminLevel = document.getElementById('adminLevelSelect').value;
    
    if (!userId) {
        showToast('Please select a user', 'error');
        return;
    }
    
    if (!adminLevel) {
        showToast('Please select an admin level', 'error');
        return;
    }
    
    try {
        if (adminLevel === 'super-admin') {
            // Grant super admin access using new portal endpoint
            await apiCall(`/api/portal/users/${userId}/super-admin/grant`, {
                method: 'PUT'
            });
            showToast('Super admin access granted successfully', 'success');
        } else if (adminLevel === 'revoke-super-admin') {
            // Revoke super admin access using new portal endpoint
            await apiCall(`/api/portal/users/${userId}/super-admin/revoke`, {
                method: 'PUT'
            });
            showToast('Super admin access revoked successfully', 'success');
        } else {
            showToast('Please select a valid action', 'error');
            return;
        }
        
        clearAdminForm();
        loadAdminUsersList();
        loadAllUsers(); // Refresh users list to show updated admin status
    } catch (error) {
        console.error('Failed to update admin level:', error);
        const errorMessage = error.message || 'Failed to update admin level';
        showToast(errorMessage, 'error');
    }
}

function clearAdminForm() {
    document.getElementById('adminUserSelect').value = '';
    document.getElementById('adminLevelSelect').value = '';
}

// JSON View Functions
function viewUserCompactJson() {
    if (!lastUserCompactResponse) {
        showToast('No user compact data available', 'error');
        return;
    }
    
    const jsonContent = document.getElementById('jsonContent');
    const prettyJson = JSON.stringify(lastUserCompactResponse, null, 2);
    jsonContent.textContent = prettyJson;
    
    // Disable syntax highlighting to avoid the malformed HTML issue
    // highlightJson(jsonContent);
    
    showModal('jsonModal');
}

function highlightJson(element) {
    const text = element.textContent;
    
    // Use a completely different approach - parse the JSON structure
    let highlighted = text;
    
    // Handle boolean values first
    highlighted = highlighted.replace(/\b(true|false)\b/g, '<span class="boolean">$1</span>');
    
    // Handle null values
    highlighted = highlighted.replace(/\b(null)\b/g, '<span class="null">$1</span>');
    
    // Handle numbers
    highlighted = highlighted.replace(/\b(\d+)\b/g, '<span class="number">$1</span>');
    
    // Handle JSON keys by looking for the pattern: "key": value
    highlighted = highlighted.replace(/"([^"]+)":/g, function(match, key) {
        return '<span class="key">"' + key + '"</span>:';
    });
    
    // Handle string values by looking for quoted strings that are not keys
    highlighted = highlighted.replace(/"([^"]+)"/g, function(match, value) {
        // If this is already wrapped in a key span, don't wrap it again
        if (match.includes('<span class="key">')) {
            return match;
        }
        return '<span class="string">"' + value + '"</span>';
    });
    
    element.innerHTML = highlighted;
}

function copyJsonToClipboard() {
    if (!lastUserCompactResponse) {
        showToast('No JSON data to copy', 'error');
        return;
    }
    
    const jsonString = JSON.stringify(lastUserCompactResponse, null, 2);
    
    navigator.clipboard.writeText(jsonString).then(() => {
        showToast('JSON copied to clipboard', 'success');
    }).catch(err => {
        console.error('Failed to copy JSON:', err);
        showToast('Failed to copy JSON', 'error');
    });
}

function addContentVersionRow() {
    const versionsDiv = document.getElementById('contentVersions');
    if (!versionsDiv) return;
    const row = document.createElement('div');
    row.className = 'content-version-row';
    row.style.marginBottom = '10px';
    row.innerHTML = `
        <div class="version-row-fields">
            <input type="text" class="version-input" placeholder="Version (e.g., v1.0)" style="margin-right:8px;">
            <input type="text" class="version-desc-input" placeholder="Version Description" style="margin-right:8px; width: 260px;">
            <input type="text" class="version-changelog-input" placeholder="Change log" style="margin-right:8px; width: 260px;">
            <button type="button" class="btn btn-danger" onclick="this.parentElement.parentElement.remove()"><i class="fas fa-trash"></i></button>
        </div>
    `;
    versionsDiv.appendChild(row);
}

// Group Resource Management Functions
async function showViewResources(groupId, groupName) {
    console.log('🔥 NEW VERSION 2.3 - showViewResources called with:', { groupId, groupName });
    console.log('Available groups:', groups);
    console.log('Groups array length:', groups.length);
    
    // If groups array is empty, try to load groups first
    if (groups.length === 0) {
        console.log('Groups array is empty, loading groups...');
        const currentOrgId = document.getElementById('currentOrgSelect').value;
        if (currentOrgId) {
            await loadGroupsByOrg(currentOrgId);
            console.log('Groups loaded, new groups array:', groups);
        } else {
            showToast('Please select an organization first', 'error');
            return;
        }
    }
    
    try {
        // Get orgId from the group data
        const group = groups.find(g => g.id === groupId);
        console.log('Found group:', group);
        if (!group || !group.orgId) {
            console.error('Group not found or missing orgId:', { group, groupId, groups });
            showToast('Group organization not found', 'error');
            return;
        }
        const orgId = group.orgId;
        console.log('Using orgId:', orgId);
        
        // Load group resources using GroupResourcesController endpoints
        const [selectedGateways, selectedContents] = await Promise.all([
            apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/gateways/selected`),
            apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/contents/selected`)
        ]);
        
        console.log('Selected gateways:', selectedGateways);
        console.log('Selected contents:', selectedContents);
        
        // Show a modal with read-only resource information
        const modal = document.getElementById('groupViewResourcesModal');
        if (!modal) {
            showToast('View Resources modal not found', 'error');
            return;
        }
        
        // Set modal title
        document.querySelector('#groupViewResourcesModal .modal-header h3').textContent = `View Resources - ${groupName}`;
        
        // Set group ID
        document.getElementById('groupViewResourcesGroupId').value = groupId;
        
        // Display gateways and contents in their respective tab containers
        const gateways = selectedGateways.content || selectedGateways || [];
        const contents = selectedContents.content || selectedContents || [];
        
        console.log('Gateways data:', gateways);
        console.log('Contents data:', contents);
        
        // Display gateways in the new UI format
        const gatewaysContainer = document.getElementById('viewSelectedGatewaysList');
        console.log('Gateways container found:', gatewaysContainer);
        if (gatewaysContainer) {
            if (gateways.length > 0) {
                gatewaysContainer.innerHTML = gateways.map(gateway => `
                    <div class="role-item selected">
                        <div class="role-info">
                            <strong>${gateway.name}</strong>
                            <small>${gateway.description || 'No description'}</small>
                        </div>
                    </div>
                `).join('');
            } else {
                gatewaysContainer.innerHTML = '<div class="empty-state"><p>No gateways assigned to this group.</p></div>';
            }
        } else {
            console.error('Gateways container not found! Element ID: viewSelectedGatewaysList');
            showToast('Error: Gateways container not found. Please refresh the page.', 'error');
            return;
        }
        
        // Display contents in the new UI format
        const contentsContainer = document.getElementById('viewSelectedContentsList');
        console.log('Contents container found:', contentsContainer);
        if (contentsContainer) {
            if (contents.length > 0) {
                contentsContainer.innerHTML = contents.map(content => `
                    <div class="role-item selected">
                        <div class="role-info">
                            <strong>${content.name}</strong>
                            <small>${content.description || 'No description'}</small>
                        </div>
                    </div>
                `).join('');
            } else {
                contentsContainer.innerHTML = '<div class="empty-state"><p>No contents assigned to this group.</p></div>';
            }
        } else {
            console.error('Contents container not found! Element ID: viewSelectedContentsList');
            showToast('Error: Contents container not found. Please refresh the page.', 'error');
            return;
        }
        
        showModal('groupViewResourcesModal');
    } catch (error) {
        console.error('Error loading group resources for view:', error);
        showToast('Failed to load group resources', 'error');
    }
}

async function showManageResources(groupId, groupName) {
    try {
        console.log('showManageResources called with:', { groupId, groupName });
        
        // Get orgId from the group data
        const group = groups.find(g => g.id === groupId);
        if (!group || !group.orgId) {
            showToast('Group organization not found', 'error');
            return;
        }
        const orgId = group.orgId;
        
        // Set group info
        document.getElementById('groupManageResourcesGroupId').value = groupId;
        document.getElementById('groupManageResourcesGroupName').value = groupName;
        
        // Load resources for the group
        await loadGroupResources(groupId, orgId);
        
        showModal('groupManageResourcesModal');
    } catch (error) {
        console.error('Error in showManageResources:', error);
        showToast('Failed to load group resources for management', 'error');
    }
}

async function loadGroupResources(groupId, orgId) {
    try {
        console.log('Loading resources for groupId:', groupId, 'orgId:', orgId);
        
        // Load gateways and contents for the organization and group
        const [orgGateways, orgContents, selectedGateways, selectedContents] = await Promise.all([
            apiCall(`/api/orgs/${orgId}/resources/gateways`),
            apiCall(`/api/orgs/${orgId}/resources/contents`),
            apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/gateways/selected`),
            apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/contents/selected`)
        ]);
        
        const orgGatewaysList = orgGateways.content || orgGateways || [];
        const orgContentsList = orgContents.content || orgContents || [];
        const selectedGatewaysList = selectedGateways.content || selectedGateways || [];
        const selectedContentsList = selectedContents.content || selectedContents || [];
        
        // Set current resources (resources already assigned to the group)
        currentGroupGateways = selectedGatewaysList || [];
        currentGroupContents = selectedContentsList || [];
        
        // Set available resources (resources in organization but not in group)
        const assignedGatewayIds = selectedGatewaysList.map(g => g.id);
        const assignedContentIds = selectedContentsList.map(c => c.id);
        
        availableGroupGateways = orgGatewaysList.filter(gateway => !assignedGatewayIds.includes(gateway.id));
        availableGroupContents = orgContentsList.filter(content => !assignedContentIds.includes(content.id));
        
        console.log('Current group gateways:', currentGroupGateways);
        console.log('Available group gateways:', availableGroupGateways);
        console.log('Current group contents:', currentGroupContents);
        console.log('Available group contents:', availableGroupContents);
        
        displayAvailableGateways();
        displaySelectedGateways();
        displayAvailableContents();
        displaySelectedContents();
    } catch (error) {
        console.error('Error loading group resources:', error);
        const errorMessage = error.message || 'Failed to load group resources';
        showToast(`Failed to load group resources: ${errorMessage}`, 'error');
    }
}

function displayAvailableGateways() {
    const container = document.getElementById('availableGatewaysList');
    
    if (!availableGroupGateways || availableGroupGateways.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>No available gateways</p></div>';
            return;
        }
        
    container.innerHTML = availableGroupGateways.map(gateway => `
        <div class="role-item" onclick="addGatewayToGroup('${gateway.id}')">
            <div class="role-info">
                <strong>${gateway.name}</strong>
                <small>${gateway.description || 'No description'}</small>
            </div>
            <button class="btn btn-sm btn-primary" onclick="event.stopPropagation(); addGatewayToGroup('${gateway.id}')">
                <i class="fas fa-plus"></i> Add
            </button>
        </div>
    `).join('');
}

function displaySelectedGateways() {
    const container = document.getElementById('selectedGatewaysList');
    
    if (!currentGroupGateways || currentGroupGateways.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>No gateways assigned</p></div>';
        return;
    }
    
    container.innerHTML = currentGroupGateways.map(gateway => `
        <div class="role-item selected">
            <div class="role-info">
                <strong>${gateway.name}</strong>
                <small>${gateway.description || 'No description'}</small>
            </div>
            <button class="btn btn-sm btn-danger" onclick="removeGatewayFromGroup('${gateway.id}')">
                <i class="fas fa-minus"></i> Remove
                    </button>
                </div>
            `).join('');
}

function displayAvailableContents() {
    const container = document.getElementById('availableContentsList');
    
    if (!availableGroupContents || availableGroupContents.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>No available contents</p></div>';
        return;
    }
    
    container.innerHTML = availableGroupContents.map(content => `
        <div class="role-item" onclick="addContentToGroup('${content.id}')">
            <div class="role-info">
                <strong>${content.name}</strong>
                <small>${content.description || 'No description'}</small>
            </div>
            <button class="btn btn-sm btn-primary" onclick="event.stopPropagation(); addContentToGroup('${content.id}')">
                <i class="fas fa-plus"></i> Add
            </button>
        </div>
    `).join('');
}

function displaySelectedContents() {
    const container = document.getElementById('selectedContentsList');
    
    if (!currentGroupContents || currentGroupContents.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>No contents assigned</p></div>';
        return;
    }
    
    container.innerHTML = currentGroupContents.map(content => `
        <div class="role-item selected">
            <div class="role-info">
                <strong>${content.name}</strong>
                <small>${content.description || 'No description'}</small>
            </div>
            <button class="btn btn-sm btn-danger" onclick="removeContentFromGroup('${content.id}')">
                <i class="fas fa-minus"></i> Remove
            </button>
        </div>
    `).join('');
}

function addGatewayToGroup(gatewayId) {
    const gateway = availableGroupGateways.find(g => g.id === gatewayId);
    if (!gateway) return;
    
    // Remove from available
    availableGroupGateways = availableGroupGateways.filter(g => g.id !== gatewayId);
    
    // Add to current
    currentGroupGateways.push(gateway);
    
    // Update display
    displayAvailableGateways();
    displaySelectedGateways();
}

function removeGatewayFromGroup(gatewayId) {
    const gateway = currentGroupGateways.find(g => g.id === gatewayId);
    if (!gateway) return;
    
    // Remove from current
    currentGroupGateways = currentGroupGateways.filter(g => g.id !== gatewayId);
    
    // Add back to available
    availableGroupGateways.push(gateway);
    
    // Update display
    displayAvailableGateways();
    displaySelectedGateways();
}

function addContentToGroup(contentId) {
    const content = availableGroupContents.find(c => c.id === contentId);
    if (!content) return;
    
    // Remove from available
    availableGroupContents = availableGroupContents.filter(c => c.id !== contentId);
    
    // Add to current
    currentGroupContents.push(content);
    
    // Update display
    displayAvailableContents();
    displaySelectedContents();
}

function removeContentFromGroup(contentId) {
    const content = currentGroupContents.find(c => c.id === contentId);
    if (!content) return;
    
    // Remove from current
    currentGroupContents = currentGroupContents.filter(c => c.id !== contentId);
    
    // Add back to available
    availableGroupContents.push(content);
    
    // Update display
    displayAvailableContents();
    displaySelectedContents();
}

async function saveGroupResourcesManagement() {
    try {
        const groupId = document.getElementById('groupManageResourcesGroupId').value;
        const orgId = document.getElementById('currentOrgSelect').value;
        
        if (!groupId || !orgId) {
            showToast('Please select an organization first', 'error');
            return;
        }
        
        console.log('Saving resources for group:', groupId);
        console.log('Gateways:', currentGroupGateways);
        console.log('Contents:', currentGroupContents);
        
        // Get current resources in the group to determine what needs to be added/removed
        const [currentGatewaysResponse, currentContentsResponse] = await Promise.all([
            apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/gateways/selected`),
            apiCall(`/api/orgs/${orgId}/groups/${groupId}/resources/contents/selected`)
        ]);
        
        const currentGatewaysInDB = currentGatewaysResponse.content || currentGatewaysResponse || [];
        const currentContentsInDB = currentContentsResponse.content || currentContentsResponse || [];
        
        const currentGatewayIds = currentGatewaysInDB.map(g => g.id);
        const currentContentIds = currentContentsInDB.map(c => c.id);
        const newGatewayIds = currentGroupGateways.map(g => g.id);
        const newContentIds = currentGroupContents.map(c => c.id);
        
        // Find gateways to add/remove
        const gatewaysToAdd = newGatewayIds.filter(id => !currentGatewayIds.includes(id));
        const gatewaysToRemove = currentGatewayIds.filter(id => !newGatewayIds.includes(id));
        
        // Find contents to add/remove
        const contentsToAdd = newContentIds.filter(id => !currentContentIds.includes(id));
        const contentsToRemove = currentContentIds.filter(id => !newContentIds.includes(id));
        
        console.log('Gateways to add:', gatewaysToAdd);
        console.log('Gateways to remove:', gatewaysToRemove);
        console.log('Contents to add:', contentsToAdd);
        console.log('Contents to remove:', contentsToRemove);
        
        // Get permission levels
        const gatewayPermission = document.getElementById('gatewayPermissionSelect').value;
        const contentPermission = document.getElementById('contentPermissionSelect').value;
        
        // Add new gateways
        if (gatewaysToAdd.length > 0) {
            await apiCall(`/api/orgs/${orgId}/groups/custom/${groupId}/bulk-assign-resources`, {
                method: 'POST',
                body: JSON.stringify({
                    resourceType: 'GATEWAY',
                    resourceIds: gatewaysToAdd,
                    permissionLevel: gatewayPermission
                })
            });
        }
        
        // Remove gateways
        if (gatewaysToRemove.length > 0) {
            await apiCall(`/api/orgs/${orgId}/groups/custom/${groupId}/bulk-unassign-resources`, {
                method: 'POST',
                body: JSON.stringify({
                    resourceType: 'GATEWAY',
                    resourceIds: gatewaysToRemove,
                    permissionLevel: gatewayPermission
                })
            });
        }
        
        // Add new contents
        if (contentsToAdd.length > 0) {
            await apiCall(`/api/orgs/${orgId}/groups/custom/${groupId}/bulk-assign-resources`, {
                method: 'POST',
                body: JSON.stringify({
                    resourceType: 'DIGITAL_CONTENT',
                    resourceIds: contentsToAdd,
                    permissionLevel: contentPermission
                })
            });
        }
        
        // Remove contents
        if (contentsToRemove.length > 0) {
            await apiCall(`/api/orgs/${orgId}/groups/custom/${groupId}/bulk-unassign-resources`, {
                method: 'POST',
                body: JSON.stringify({
                    resourceType: 'DIGITAL_CONTENT',
                    resourceIds: contentsToRemove,
                    permissionLevel: contentPermission
                })
            });
        }
        
        showToast('Group resources updated successfully', 'success');
        closeModal('groupManageResourcesModal');
        
        // Refresh the groups list to show updated resource counts
        if (orgId) {
            loadGroupsByOrg(orgId);
        }
        
    } catch (error) {
        console.error('Group resources save error:', error);
        const errorMessage = error.message || 'Failed to save group resources';
        showToast(`Failed to save group resources: ${errorMessage}`, 'error');
    }
}


// Debug: Check if functions are defined at the end of script
console.log('Script loaded. Checking function definitions:');
console.log('window.testFunction:', typeof window.testFunction);
console.log('window.showViewResources:', typeof window.showViewResources);
console.log('window.showManageResources:', typeof window.showManageResources);

// Group Roles Management Functions
let currentGroupRoles = [];
let availableGroupRoles = [];

async function showViewRoles(groupId, groupName) {
    try {
        console.log('showViewRoles called with:', { groupId, groupName });
        
        // Get orgId from the group data
        const group = groups.find(g => g.id === groupId);
        if (!group || !group.orgId) {
            showToast('Group organization not found', 'error');
            return;
        }
        const orgId = group.orgId;
        
        // Set group info
        document.getElementById('groupViewRolesGroupId').value = groupId;
        document.getElementById('groupViewRolesGroupName').value = groupName;
        
        // Load roles for the group
        await loadGroupRolesForView(groupId, orgId);
        
        showModal('groupViewRolesModal');
    } catch (error) {
        console.error('Error in showViewRoles:', error);
        showToast('Failed to load group roles for view', 'error');
    }
}

async function loadGroupRolesForView(groupId, orgId) {
    try {
        console.log('Loading roles for view - groupId:', groupId, 'orgId:', orgId);
        
        // Load the specific group details to get assigned roles
        const groupResponse = await apiCall(`/api/orgs/${orgId}/groups/${groupId}`);
        const group = groupResponse;
        
        console.log('Group details loaded:', group);
        
        // Load all roles for the organization to get role details
        const rolesResponse = await apiCall(`/api/orgs/${orgId}/roles`);
        const allRoles = rolesResponse.content || rolesResponse || [];
        
        console.log('All roles loaded:', allRoles);
        
        // Filter to get only the roles assigned to this group
        const assignedRoleIds = group.roleIds || [];
        const assignedRoles = allRoles.filter(role => assignedRoleIds.includes(role.id));
        
        console.log('Assigned roles:', assignedRoles);
        
        // Display assigned roles with names
        displayViewSelectedRoles(assignedRoles);
    } catch (error) {
        console.error('Error loading group roles for view:', error);
        const errorMessage = error.message || 'Failed to load group roles';
        showToast(`Failed to load group roles: ${errorMessage}`, 'error');
    }
}

function displayViewSelectedRoles(roles) {
    const container = document.getElementById('viewSelectedRolesList');
    
    if (!roles || roles.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>No roles assigned</p></div>';
        return;
    }
    
    // Display roles with names and descriptions
    container.innerHTML = roles.map(role => `
        <div class="role-item selected">
            <div class="role-info">
                <strong>${role.name}</strong>
                <small>${role.description || 'No description available'}</small>
            </div>
        </div>
    `).join('');
}

function switchViewTab(tabId) {
    // Hide all tab contents
    document.querySelectorAll('.tab-content').forEach(content => {
        content.classList.remove('active');
    });
    
    // Remove active class from all tab buttons
    document.querySelectorAll('.tab-button').forEach(button => {
        button.classList.remove('active');
    });
    
    // Show selected tab content
    const selectedTab = document.getElementById(tabId);
    if (selectedTab) {
        selectedTab.classList.add('active');
    }
    
    // Add active class to clicked button
    const clickedButton = document.querySelector(`[onclick="switchViewTab('${tabId}')"]`);
    if (clickedButton) {
        clickedButton.classList.add('active');
    }
}

async function showManageRoles(groupId, groupName) {
    try {
        console.log('showManageRoles called with:', { groupId, groupName });
        
        // Set group info
        document.getElementById('groupRolesManagementGroupId').value = groupId;
        document.getElementById('groupRolesManagementGroupName').value = groupName;
        
        // Load roles for the group
        await loadGroupRoles(groupId);
        
        // Re-enable role management for custom groups
        const availableRolesContainer = document.getElementById('availableRolesList');
        const selectedRolesContainer = document.getElementById('selectedRolesList');
        
        // Make the interface interactive
        if (availableRolesContainer) {
            availableRolesContainer.style.pointerEvents = 'auto';
            availableRolesContainer.style.opacity = '1';
        }
        if (selectedRolesContainer) {
            selectedRolesContainer.style.pointerEvents = 'auto';
            selectedRolesContainer.style.opacity = '1';
        }
        
        // Show the save button for custom groups
        const saveButton = document.querySelector('#groupRolesManagementModal .btn-primary');
        if (saveButton) {
            saveButton.style.display = 'inline-block';
        }
        
        showModal('groupRolesManagementModal');
    } catch (error) {
        console.error('Error in showManageRoles:', error);
        showToast('Failed to load group roles', 'error');
    }
}

async function loadGroupRoles(groupId) {
    try {
        console.log('Loading roles for groupId:', groupId);
        
        // Get current organization ID
        const orgId = document.getElementById('currentOrgSelect').value;
        if (!orgId) {
            showToast('Please select an organization first', 'error');
            return;
        }
        
        // Get all roles in the organization
        const allRolesResponse = await apiCall(`/api/orgs/${orgId}/roles`);
        const allRoles = allRolesResponse.content || allRolesResponse;
        
        // Get the specific group to see its current roles
        const groupResponse = await apiCall(`/api/orgs/${orgId}/groups/${groupId}`);
        const group = groupResponse;
        
        // Set available roles (all roles in organization)
        availableGroupRoles = allRoles || [];
        
        // Set current roles (roles assigned to this group)
        currentGroupRoles = [];
        if (group.roleIds && group.roleIds.length > 0) {
            currentGroupRoles = allRoles.filter(role => group.roleIds.includes(role.id));
        }
        
        console.log('Available roles:', availableGroupRoles);
        console.log('Current roles:', currentGroupRoles);
        
        displayAvailableRoles();
        displaySelectedRoles();
    } catch (error) {
        console.error('Error loading group roles:', error);
        const errorMessage = error.message || 'Failed to load group roles';
        showToast(`Failed to load group roles: ${errorMessage}`, 'error');
    }
}

function displayAvailableRoles() {
    const container = document.getElementById('availableRolesList');
    
    if (!availableGroupRoles || availableGroupRoles.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>No available roles</p></div>';
        return;
    }
    
    container.innerHTML = availableGroupRoles.map(role => `
        <div class="role-item" onclick="addRoleToGroup('${role.id}')">
            <div class="role-info">
                <strong>${role.name}</strong>
                <small>${role.description || 'No description'}</small>
            </div>
            <button class="btn btn-sm btn-primary" onclick="event.stopPropagation(); addRoleToGroup('${role.id}')">
                <i class="fas fa-plus"></i> Add
            </button>
        </div>
    `).join('');
}

function displaySelectedRoles() {
    const container = document.getElementById('selectedRolesList');
    
    if (!currentGroupRoles || currentGroupRoles.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>No roles assigned</p></div>';
        return;
    }
    
    container.innerHTML = currentGroupRoles.map(role => `
        <div class="role-item selected">
            <div class="role-info">
                <strong>${role.name}</strong>
                <small>${role.description || 'No description'}</small>
                <span class="role-badge ${role.isCustomRole ? 'custom' : 'default'}">${role.isCustomRole ? 'Custom' : 'Default'}</span>
            </div>
            <button class="btn btn-sm btn-danger" onclick="removeRoleFromGroup('${role.id}')">
                <i class="fas fa-minus"></i> Remove
            </button>
        </div>
    `).join('');
}

function addRoleToGroup(roleId) {
    const role = availableGroupRoles.find(r => r.id === roleId);
    if (!role) return;
    
    // Remove from available
    availableGroupRoles = availableGroupRoles.filter(r => r.id !== roleId);
    
    // Add to current
    currentGroupRoles.push(role);
    
    // Update display
    displayAvailableRoles();
    displaySelectedRoles();
}

function removeRoleFromGroup(roleId) {
    const role = currentGroupRoles.find(r => r.id === roleId);
    if (!role) return;
    
    // Remove from current
    currentGroupRoles = currentGroupRoles.filter(r => r.id !== roleId);
    
    // Add back to available
    availableGroupRoles.push(role);
    
    // Update display
    displayAvailableRoles();
    displaySelectedRoles();
}

async function saveGroupRolesManagement() {
    try {
        const groupId = document.getElementById('groupRolesManagementGroupId').value;
        const roleIds = currentGroupRoles.map(role => role.id);
        
        // Get current organization ID
        const orgId = document.getElementById('currentOrgSelect').value;
        if (!orgId) {
            showToast('Please select an organization first', 'error');
            return;
        }
        
        console.log('Saving roles for group:', groupId, 'Role IDs:', roleIds);
        
        // Update the group with new role IDs using the updateCustomGroup endpoint
        await apiCall(`/api/orgs/${orgId}/groups/custom/${groupId}`, {
            method: 'PUT',
            body: JSON.stringify({ roleIds: roleIds })
        });
        
        showToast('Group roles updated successfully', 'success');
        closeModal('groupRolesManagementModal');
        
        // Refresh the groups list to show updated roles
        loadGroups();
    } catch (error) {
        console.error('Error saving group roles:', error);
        showToast(error.message || 'Failed to save group roles', 'error');
    }
} 