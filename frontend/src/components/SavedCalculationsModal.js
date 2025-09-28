import React, { useEffect } from 'react';
import { X } from 'lucide-react';
import { savedInputsService } from '../services/savedInputsService';

const SavedCalculationsModal = ({ 
  isOpen, 
  onClose, 
  savedInputs, 
  onLoadInput, 
  onDeleteInput 
}) => {
  // Handle ESC key press to close modal
  useEffect(() => {
    const handleKeyDown = (event) => {
      if (event.key === 'Escape' && isOpen) {
        onClose();
      }
    };

    if (isOpen) {
      document.addEventListener('keydown', handleKeyDown);
    }

    return () => {
      document.removeEventListener('keydown', handleKeyDown);
    };
  }, [isOpen, onClose]);

  if (!isOpen) return null;

  return (
    <div 
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        zIndex: 99999,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: '20px'
      }}
      onClick={(e) => {
        // Close modal if clicking on the backdrop
        if (e.target === e.currentTarget) {
          onClose();
        }
      }}
    >
      <div 
        style={{
          background: 'rgba(255, 255, 255, 0.15)',
          backdropFilter: 'blur(20px)',
          borderRadius: 'var(--border-radius)',
          border: '1px solid rgba(255, 255, 255, 0.2)',
          boxShadow: '0 8px 32px rgba(31, 38, 135, 0.37)',
          padding: '24px',
          maxHeight: '80vh',
          maxWidth: '500px',
          width: '100%',
          overflow: 'auto',
          animation: 'slide-up 0.6s ease-out'
        }}
        onClick={(e) => {
          // Prevent clicks inside the modal from closing it
          e.stopPropagation();
        }}
      >
        <div style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          marginBottom: '16px'
        }}>
              <h3 id="modal-title" style={{ 
                margin: 0, 
                color: 'rgba(255, 255, 255, 0.95)',
                fontSize: '1.5rem',
                fontWeight: '700',
                textShadow: '0 2px 10px rgba(0, 0, 0, 0.3)',
                letterSpacing: '-0.01em'
              }}>
                Saved Calculations
              </h3>
          <button
            onClick={onClose}
            aria-label="Close saved calculations dialog"
            style={{
              background: 'rgba(255, 255, 255, 0.1)',
              border: '1px solid rgba(255, 255, 255, 0.2)',
              borderRadius: '12px',
              cursor: 'pointer',
              padding: '8px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              transition: 'var(--transition-fast)'
            }}
          >
            <X size={18} color="rgba(255, 255, 255, 0.8)" aria-hidden="true" />
          </button>
        </div>
        
        {savedInputs.length === 0 ? (
          <p style={{ 
            color: 'rgba(255, 255, 255, 0.7)', 
            textAlign: 'center', 
            padding: '40px 20px',
            fontStyle: 'italic',
            fontSize: '16px',
            lineHeight: '1.5'
          }}>
            No saved calculations yet. Your calculations will be automatically saved here.
          </p>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            {savedInputs.map((input) => (
              <div
                key={input.id}
                style={{
                  background: 'rgba(255, 255, 255, 0.05)',
                  border: '1px solid rgba(255, 255, 255, 0.1)',
                  borderRadius: '12px',
                  padding: '16px',
                  transition: 'var(--transition-fast)'
                }}
              >
                <div style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'flex-start',
                  marginBottom: '8px'
                }}>
                  <div style={{ flex: 1 }}>
                        <h4 style={{ 
                          margin: '0 0 4px 0', 
                          color: 'rgba(255, 255, 255, 0.9)',
                          fontSize: '16px',
                          fontWeight: '600'
                        }}>
                          {input.name}
                        </h4>
                        <p style={{ 
                          margin: 0, 
                          color: 'rgba(255, 255, 255, 0.6)',
                          fontSize: '14px'
                        }}>
                          {savedInputsService.formatTimestamp(input.timestamp)}
                        </p>
                  </div>
                  <div style={{ display: 'flex', gap: '6px' }}>
                    <button
                      onClick={() => onLoadInput(input.id)}
                      aria-label={`Load saved calculation: ${input.name}`}
                      style={{
                        background: 'rgba(16, 185, 129, 0.2)',
                        color: 'rgba(255, 255, 255, 0.9)',
                        border: '1px solid rgba(16, 185, 129, 0.3)',
                        borderRadius: '8px',
                        padding: '8px 12px',
                        fontSize: '12px',
                        cursor: 'pointer',
                        fontWeight: '600',
                        transition: 'var(--transition-fast)'
                      }}
                    >
                      Load
                    </button>
                    <button
                      onClick={() => onDeleteInput(input.id)}
                      aria-label={`Delete saved calculation: ${input.name}`}
                      style={{
                        background: 'rgba(239, 68, 68, 0.2)',
                        color: 'rgba(255, 255, 255, 0.9)',
                        border: '1px solid rgba(239, 68, 68, 0.3)',
                        borderRadius: '8px',
                        padding: '8px 12px',
                        fontSize: '12px',
                        cursor: 'pointer',
                        fontWeight: '600',
                        transition: 'var(--transition-fast)'
                      }}
                    >
                      Delete
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default SavedCalculationsModal;
