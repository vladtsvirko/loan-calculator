const SAVED_INPUTS_KEY = 'credit-calculator-saved-inputs';
const MAX_SAVED_INPUTS = 100;

export const savedInputsService = {
  // Save a new input configuration (auto-save on calculation)
  saveInput(inputData) {
    try {
      const savedInputs = this.getSavedInputs();
      
      // Create a unique key for this input configuration
      const inputKey = this.generateInputKey(inputData);
      
      // Check if this exact configuration already exists
      const existingIndex = savedInputs.findIndex(input => input.key === inputKey);
      
      // Debug logging
      console.log('Uniqueness check:', {
        inputKey: inputKey,
        existingIndex: existingIndex,
        totalSavedInputs: savedInputs.length,
        existingKeys: savedInputs.map(input => input.key)
      });
      
      if (existingIndex !== -1) {
        // Update existing input with new timestamp, preserve original id
        savedInputs[existingIndex] = {
          ...savedInputs[existingIndex],
          name: this.generateInputName(inputData),
          timestamp: new Date().toISOString(),
          data: inputData
        };
      } else {
        // Add new input with new id
        const newInput = {
          id: Date.now().toString(),
          key: inputKey,
          name: this.generateInputName(inputData),
          timestamp: new Date().toISOString(),
          data: inputData
        };
        savedInputs.unshift(newInput);
      }
      
      // Sort by timestamp (most recent first) and keep only the last 100 inputs
      const sortedInputs = savedInputs
        .sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp))
        .slice(0, MAX_SAVED_INPUTS);
      
      localStorage.setItem(SAVED_INPUTS_KEY, JSON.stringify(sortedInputs));
      return true;
    } catch (error) {
      console.error('Error saving input:', error);
      return false;
    }
  },

  // Get all saved inputs
  getSavedInputs() {
    try {
      const saved = localStorage.getItem(SAVED_INPUTS_KEY);
      return saved ? JSON.parse(saved) : [];
    } catch (error) {
      console.error('Error loading saved inputs:', error);
      return [];
    }
  },

  // Get the latest saved input (most recent by timestamp)
  getLatestInput() {
    try {
      const savedInputs = this.getSavedInputs();
      if (savedInputs.length === 0) {
        return null;
      }
      
      // Inputs are already sorted by timestamp (most recent first)
      return savedInputs[0];
    } catch (error) {
      console.error('Error loading latest input:', error);
      return null;
    }
  },

  // Load a specific input by ID
  loadInput(inputId) {
    try {
      const savedInputs = this.getSavedInputs();
      const input = savedInputs.find(input => input.id === inputId);
      return input ? input.data : null;
    } catch (error) {
      console.error('Error loading input:', error);
      return null;
    }
  },

  // Delete a specific input by ID
  deleteInput(inputId) {
    try {
      const savedInputs = this.getSavedInputs();
      const filteredInputs = savedInputs.filter(input => input.id !== inputId);
      localStorage.setItem(SAVED_INPUTS_KEY, JSON.stringify(filteredInputs));
      return true;
    } catch (error) {
      console.error('Error deleting input:', error);
      return false;
    }
  },

  // Clear all saved inputs
  clearAllInputs() {
    try {
      localStorage.removeItem(SAVED_INPUTS_KEY);
      return true;
    } catch (error) {
      console.error('Error clearing inputs:', error);
      return false;
    }
  },

  // Generate a unique key for the input configuration
  generateInputKey(inputData) {
    const keyData = {
      principalAmount: parseFloat(inputData.principalAmount) || 0,
      startDate: inputData.startDate || '',
      paymentMethod: inputData.paymentMethod || 'EQUAL_PRINCIPAL_PAY',
      interestRatePeriods: (inputData.interestRatePeriods || []).map(period => ({
        periodNumber: parseInt(period.periodNumber) || 0,
        interestRate: parseFloat(period.interestRate) || 0,
        durationMonths: parseInt(period.durationMonths) || 0,
        interestOnly: Boolean(period.interestOnly)
      }))
    };
    
    return JSON.stringify(keyData);
  },

  // Generate a descriptive name for the input
  generateInputName(inputData) {
    const principal = parseFloat(inputData.principalAmount) || 0;
    const startDate = inputData.startDate || '';
    const paymentMethod = inputData.paymentMethod || 'EQUAL_PRINCIPAL_PAY';
    
    const principalFormatted = principal.toLocaleString();
    const dateFormatted = startDate ? new Date(startDate).toLocaleDateString() : 'No date';
    const methodFormatted = paymentMethod === 'ANNUITY' ? 'Annuity' : 'Equal Principal';
    
    return `${principalFormatted} - ${methodFormatted} - ${dateFormatted}`;
  },

  // Format timestamp for display
  formatTimestamp(timestamp) {
    try {
      const date = new Date(timestamp);
      return date.toLocaleString();
    } catch (error) {
      return 'Unknown date';
    }
  }
};
