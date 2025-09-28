import React, { useState } from 'react';
import { Edit3, Plus } from 'lucide-react';

const PaymentTable = ({ paymentData, additionalPayments, onAdditionalPaymentChange }) => {
  const [editingPeriod, setEditingPeriod] = useState(null);
  const [editValue, setEditValue] = useState('');

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-US', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    }).format(amount);
  };

  const formatPercentage = (rate) => {
    return `${(rate * 100).toFixed(2)}%`;
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  const handleEditStart = (periodNumber, currentAdditionalPayment) => {
    setEditingPeriod(periodNumber);
    setEditValue(currentAdditionalPayment.toString());
  };

  const handleEditSave = () => {
    const additionalPayment = parseFloat(editValue);
    if (!isNaN(additionalPayment) && additionalPayment >= 0) {
      onAdditionalPaymentChange(editingPeriod, additionalPayment);
    }
    setEditingPeriod(null);
    setEditValue('');
  };

  const handleEditCancel = () => {
    setEditingPeriod(null);
    setEditValue('');
  };

  const handleEditKeyPress = (e) => {
    if (e.key === 'Enter') {
      handleEditSave();
    } else if (e.key === 'Escape') {
      handleEditCancel();
    }
  };

  const handleEditBlur = () => {
    handleEditSave();
  };


  return (
    <div style={{
      background: 'rgba(255, 255, 255, 0.05)',
      backdropFilter: 'blur(20px)',
      borderRadius: 'var(--border-radius)',
      border: '1px solid rgba(255, 255, 255, 0.1)',
      boxShadow: '0 8px 32px rgba(31, 38, 135, 0.37)',
      padding: 'var(--spacing-lg)',
      height: '100%',
      display: 'flex',
      flexDirection: 'column',
      animation: 'slide-up 0.6s ease-out',
      animationDelay: '0.2s',
      animationFillMode: 'both'
    }}>
      <div style={{ 
        marginBottom: '16px', 
        padding: '12px', 
        background: 'rgba(255, 255, 255, 0.05)', 
        borderRadius: '8px',
        fontSize: '14px',
        color: 'rgba(255, 255, 255, 0.7)',
        border: '1px solid rgba(255, 255, 255, 0.1)'
      }}>
        <strong>Note:</strong> Click the edit icon next to any payment amount to set a custom additional payment for that period. 
        The system will automatically adjust the principal payment while keeping the interest payment the same.
      </div>
      
      <div style={{ 
        position: 'relative',
        overflowY: 'auto',
        overflowX: 'hidden',
        height: '100%',
        marginTop: '16px',
        borderRadius: 'var(--border-radius)',
        background: 'rgba(255, 255, 255, 0.05)',
        backdropFilter: 'blur(20px)',
        border: '1px solid rgba(255, 255, 255, 0.1)',
        boxShadow: '0 4px 20px rgba(0, 0, 0, 0.2)',
        display: 'flex',
        flexDirection: 'column'
      }}>
        <table role="table" aria-labelledby="payment-schedule" aria-describedby="table-description" style={{
          width: '100%',
          maxWidth: '100%',
          borderCollapse: 'collapse',
          background: 'transparent',
          margin: 0,
          tableLayout: 'fixed',
          flex: 1,
          height: '100%'
        }}>
          <caption id="table-description" className="sr-only">
            Detailed payment schedule showing each payment period with interest, principal, and total amounts
          </caption>
          <thead>
            <tr>
              <th scope="col" style={{ textAlign: 'center' }}>Period</th>
              <th scope="col" style={{ textAlign: 'center' }}>Interest Rate</th>
              <th scope="col" style={{ textAlign: 'center' }}>Payment Date</th>
              <th scope="col" style={{ textAlign: 'center' }}>Principal Balance</th>
              <th scope="col" style={{ textAlign: 'center' }}>Interest Payment</th>
              <th scope="col" style={{ textAlign: 'right' }}>Principal Payment</th>
              <th scope="col" style={{ textAlign: 'left' }}>Overpay</th>
              <th scope="col" style={{ textAlign: 'center' }}>Total Payment</th>
              <th scope="col" style={{ textAlign: 'center' }}>Saved on Interest</th>
            </tr>
          </thead>
          <tbody>
            {paymentData && paymentData.paymentEntries ? paymentData.paymentEntries.map((entry) => (
              <tr 
                key={entry.periodNumber}
                className={entry.isCustomPayment ? 'custom-payment' : entry.isInterestOnly ? 'interest-only-payment' : ''}
                aria-label={`Payment period ${entry.periodNumber}${entry.isCustomPayment ? ' with custom payment' : ''}${entry.isInterestOnly ? ' interest only' : ''}`}
              >
                <td scope="row" style={{ textAlign: 'center' }}>{entry.periodNumber}</td>
                <td style={{ textAlign: 'center' }}>{formatPercentage(entry.interestRate)}</td>
                <td style={{ textAlign: 'center' }}>{formatDate(entry.paymentDate)}</td>
                <td style={{ textAlign: 'center' }}>{formatCurrency(entry.principalBalance)}</td>
                <td style={{ textAlign: 'center' }}>{formatCurrency(entry.interestPayment)}</td>
                <td style={{ textAlign: 'right' }}>{formatCurrency(entry.principalPayment)}</td>
                <td style={{ textAlign: 'left' }}>
                  {editingPeriod === entry.periodNumber ? (
                    <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                      <Plus size={12} color="rgba(255, 255, 255, 0.6)" aria-hidden="true" />
                      <input
                        type="number"
                        value={editValue}
                        onChange={(e) => setEditValue(e.target.value)}
                        onKeyPress={handleEditKeyPress}
                        onBlur={handleEditBlur}
                        aria-label={`Overpay for period ${entry.periodNumber}`}
                        style={{
                          width: '100%',
                          maxWidth: '80px',
                          padding: '6px 8px',
                          background: 'rgba(255, 255, 255, 0.1)',
                          border: '1px solid rgba(255, 255, 255, 0.2)',
                          borderRadius: '8px',
                          fontSize: '12px',
                          color: 'rgba(255, 255, 255, 0.9)',
                          backdropFilter: 'blur(10px)',
                          outline: 'none',
                          transition: 'var(--transition-fast)'
                        }}
                        placeholder="0.00"
                        step="0.01"
                        min="0"
                        autoFocus
                      />
                    </div>
                  ) : (
                    <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                      <Plus size={12} color="rgba(255, 255, 255, 0.6)" aria-hidden="true" />
                      <span style={{ 
                        fontSize: '12px', 
                        color: 'rgba(255, 255, 255, 0.8)',
                        fontWeight: '500'
                      }}>
                        {formatCurrency(entry.overpay)}
                      </span>
                      <button
                        onClick={() => handleEditStart(entry.periodNumber, entry.overpay)}
                        aria-label={`Edit overpay for period ${entry.periodNumber}`}
                        style={{ 
                          background: 'rgba(255, 255, 255, 0.1)', 
                          border: '1px solid rgba(255, 255, 255, 0.2)', 
                          cursor: 'pointer',
                          padding: '4px',
                          borderRadius: '6px',
                          transition: 'var(--transition-fast)',
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center'
                        }}
                        title="Edit overpay amount"
                        onMouseEnter={(e) => {
                          e.target.style.background = 'rgba(255, 255, 255, 0.15)';
                          e.target.style.borderColor = 'rgba(255, 255, 255, 0.3)';
                        }}
                        onMouseLeave={(e) => {
                          e.target.style.background = 'rgba(255, 255, 255, 0.1)';
                          e.target.style.borderColor = 'rgba(255, 255, 255, 0.2)';
                        }}
                      >
                        <Edit3 size={14} color="rgba(255, 255, 255, 0.7)" aria-hidden="true" />
                      </button>
                    </div>
                  )}
                </td>
                <td style={{ textAlign: 'center' }}>{formatCurrency(entry.totalPayment)}</td>
                <td style={{ 
                  textAlign: 'center', 
                  fontWeight: '500',
                  textShadow: '0 0 8px rgba(34, 197, 94, 0.4), 0 0 12px rgba(34, 197, 94, 0.2)'
                }}>
                  {formatCurrency(entry.paymentReduced || 0)}
                </td>
              </tr>
            )) : (
              <tr>
                <td colSpan="9" style={{ 
                  textAlign: 'center', 
                  padding: '40px 20px',
                  color: 'rgba(255, 255, 255, 0.6)',
                  fontStyle: 'italic'
                }}>
                  No payment data available. Please fill in the loan parameters and click "Calculate Payments" to see the payment schedule.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default PaymentTable;
