import React, { useState, useEffect, useCallback } from 'react';
import axios from 'axios';
import { useTranslation } from 'react-i18next';

const AlertManager = ({ currencyDetails, userId, isMobile, API_BASE_URL }) => {
  const { t } = useTranslation();
  
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [smsStatus, setSmsStatus] = useState(null);
  const [testingSms, setTestingSms] = useState(false);
  const [editingAlert, setEditingAlert] = useState(null);
  
  // Form state
  const [fromCurrency, setFromCurrency] = useState('USD');
  const [toCurrency, setToCurrency] = useState('EUR');
  const [targetRate, setTargetRate] = useState('');
  const [conditionType, setConditionType] = useState('ABOVE');
  const [phoneNumbers, setPhoneNumbers] = useState(['']); // Multiple phone numbers
  const [smsEnabled, setSmsEnabled] = useState(true);
  
  // Stats
  const [stats, setStats] = useState({
    totalAlerts: 0,
    activeAlerts: 0,
    triggeredAlerts: 0,
    smsEnabledCount: 0,
    totalPhoneNumbers: 0
  });

  const checkSmsStatus = useCallback(async () => {
    try {
      const response = await axios.get(`${API_BASE_URL.replace('/currency', '/alerts')}/sms-status`);
      if (response.data.success) {
        setSmsStatus(response.data);
        console.log('SMS Status:', response.data);
      }
    } catch (err) {
      console.error('Error checking SMS status:', err);
      setSmsStatus({ 
        smsEnabled: false, 
        twilioConnected: false,
        twilioConfigured: false,
        error: err.response?.data?.error || err.message
      });
    }
  }, [API_BASE_URL]);

  // Test SMS to multiple numbers
  const testSms = async () => {
    const validPhoneNumbers = phoneNumbers.filter(phone => phone && isValidPhoneNumber(phone));
    
    if (validPhoneNumbers.length === 0) {
      setError('Please enter at least one valid phone number to test SMS');
      return;
    }

    try {
      setTestingSms(true);
      setError('');
      const response = await axios.post(`${API_BASE_URL.replace('/currency', '/alerts')}/test-sms`, {
        phoneNumbers: validPhoneNumbers
      });

      if (response.data.success) {
        const successCount = response.data.successCount || 0;
        const failCount = response.data.failCount || 0;
        
        if (successCount > 0) {
          setSuccess(`Test SMS sent successfully to ${successCount} number(s)! ${failCount > 0 ? `${failCount} failed.` : ''}`);
        } else {
          setError('All test SMS failed to send');
        }
        setTimeout(() => setSuccess(''), 5000);
      } else {
        throw new Error(response.data.error || 'Failed to send test SMS');
      }
    } catch (err) {
      const errorMsg = err.response?.data?.error || err.message || 'Failed to send test SMS';
      setError(`SMS Test Failed: ${errorMsg}`);
    } finally {
      setTestingSms(false);
    }
  };

  const fetchAlerts = useCallback(async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API_BASE_URL.replace('/currency', '/alerts')}/user/${userId}`);
      
      if (response.data.success) {
        setAlerts(response.data.alerts || []);
        
        setStats({
          totalAlerts: response.data.alerts?.length || 0,
          activeAlerts: response.data.activeCount || 0,
          triggeredAlerts: response.data.triggeredCount || 0,
          smsEnabledCount: response.data.smsEnabledCount || 0,
          totalPhoneNumbers: response.data.totalPhoneNumbers || 0
        });
      } else {
        throw new Error(response.data.error || 'Failed to fetch alerts');
      }
    } catch (err) {
      console.error('Error fetching alerts:', err);
      setError(err.response?.data?.error || err.message || 'Failed to load alerts');
    } finally {
      setLoading(false);
    }
  }, [API_BASE_URL, userId]);

  const fetchDetailedStats = useCallback(async () => {
    try {
      const response = await axios.get(`${API_BASE_URL.replace('/currency', '/alerts')}/user/${userId}/detailed-stats`);
      if (response.data.success) {
        setStats(response.data.stats);
      }
    } catch (err) {
      console.error('Error fetching stats:', err);
    }
  }, [API_BASE_URL, userId]);

  useEffect(() => {
    fetchAlerts();
    fetchDetailedStats();
    checkSmsStatus();
    
    const interval = setInterval(() => {
      fetchAlerts();
    }, 30000);
    
    return () => clearInterval(interval);
  }, [fetchAlerts, fetchDetailedStats, checkSmsStatus]);

  // Phone number management
  const addPhoneNumberField = () => {
    setPhoneNumbers([...phoneNumbers, '']);
  };

  const removePhoneNumberField = (index) => {
    if (phoneNumbers.length > 1) {
      const newPhoneNumbers = phoneNumbers.filter((_, i) => i !== index);
      setPhoneNumbers(newPhoneNumbers);
    }
  };

  const updatePhoneNumber = (index, value) => {
    const newPhoneNumbers = [...phoneNumbers];
    newPhoneNumbers[index] = value;
    setPhoneNumbers(newPhoneNumbers);
  };

  const getValidPhoneNumbers = () => {
    return phoneNumbers.filter(phone => phone && isValidPhoneNumber(phone));
  };

  const createAlert = async (e) => {
    e.preventDefault();
    
    if (!targetRate || parseFloat(targetRate) <= 0) {
      setError('Please enter a valid target rate');
      return;
    }

    const validPhoneNumbers = getValidPhoneNumbers();
    if (smsEnabled && validPhoneNumbers.length === 0) {
      setError('Please enter at least one valid phone number with country code (e.g., +1234567890)');
      return;
    }

    try {
      setLoading(true);
      const response = await axios.post(`${API_BASE_URL.replace('/currency', '/alerts')}/create`, {
        userId,
        fromCurrency,
        toCurrency,
        targetRate: parseFloat(targetRate),
        conditionType,
        phoneNumbers: smsEnabled ? validPhoneNumbers : []
      });

      if (response.data.success) {
        setSuccess(`Alert created successfully!${smsEnabled ? ` SMS enabled for ${validPhoneNumbers.length} number(s).` : ''}`);
        setShowCreateForm(false);
        resetForm();
        fetchAlerts();
        setTimeout(() => setSuccess(''), 5000);
      } else {
        throw new Error(response.data.error || 'Failed to create alert');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to create alert');
    } finally {
      setLoading(false);
    }
  };

  const resetForm = () => {
    setFromCurrency('USD');
    setToCurrency('EUR');
    setTargetRate('');
    setConditionType('ABOVE');
    setPhoneNumbers(['']);
    setSmsEnabled(true);
    setEditingAlert(null);
  };

  const isValidPhoneNumber = (phone) => {
    if (!phone) return false;
    const cleaned = phone.replace(/[^\d+]/g, '');
    return cleaned.startsWith('+') && cleaned.length >= 11 && cleaned.length <= 16;
  };

  const maskPhoneNumber = (phone) => {
    if (!phone || phone.length < 4) return '***';
    return '***' + phone.slice(-4);
  };

  // Edit alert phone numbers
  const editAlertPhoneNumbers = (alert) => {
    setEditingAlert(alert);
    setPhoneNumbers(alert.phoneNumbers && alert.phoneNumbers.length > 0 ? [...alert.phoneNumbers] : ['']);
    setSmsEnabled(alert.smsEnabled !== false);
  };

  const updateAlertPhoneNumbers = async (e) => {
    e.preventDefault();
    
    const validPhoneNumbers = getValidPhoneNumbers();
    if (smsEnabled && validPhoneNumbers.length === 0) {
      setError('Please enter at least one valid phone number with country code (e.g., +1234567890)');
      return;
    }

    try {
      setLoading(true);
      const response = await axios.put(`${API_BASE_URL.replace('/currency', '/alerts')}/${editingAlert.id}/sms-settings`, {
        smsEnabled,
        phoneNumbers: smsEnabled ? validPhoneNumbers : []
      });

      if (response.data.success) {
        setSuccess(`Alert updated successfully!${smsEnabled ? ` SMS enabled for ${validPhoneNumbers.length} number(s).` : ' SMS disabled.'}`);
        setEditingAlert(null);
        resetForm();
        fetchAlerts();
        setTimeout(() => setSuccess(''), 5000);
      } else {
        throw new Error(response.data.error || 'Failed to update alert');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to update alert');
    } finally {
      setLoading(false);
    }
  };

  const toggleAlert = async (alertId, isActive) => {
    try {
      const response = await axios.post(`${API_BASE_URL.replace('/currency', '/alerts')}/${alertId}/toggle`, {
        isActive
      });

      if (response.data.success) {
        setSuccess(`Alert ${isActive ? 'activated' : 'deactivated'} successfully!`);
        fetchAlerts();
        setTimeout(() => setSuccess(''), 3000);
      } else {
        throw new Error(response.data.error || 'Failed to toggle alert');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to toggle alert');
    }
  };

  const deleteAlert = async (alertId) => {
    if (!window.confirm('Are you sure you want to delete this alert?')) {
      return;
    }

    try {
      const response = await axios.delete(`${API_BASE_URL.replace('/currency', '/alerts')}/${alertId}`);

      if (response.data.success) {
        setSuccess('Alert deleted successfully!');
        fetchAlerts();
        setTimeout(() => setSuccess(''), 3000);
      } else {
        throw new Error(response.data.error || 'Failed to delete alert');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to delete alert');
    }
  };

  const resetAlert = async (alertId) => {
    try {
      const response = await axios.post(`${API_BASE_URL.replace('/currency', '/alerts')}/${alertId}/reset`);

      if (response.data.success) {
        setSuccess('Alert reset successfully!');
        fetchAlerts();
        setTimeout(() => setSuccess(''), 3000);
      } else {
        throw new Error(response.data.error || 'Failed to reset alert');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to reset alert');
    }
  };

  const forceTriggerAlert = async (alertId) => {
    try {
      const response = await axios.post(`${API_BASE_URL.replace('/currency', '/alerts')}/${alertId}/force-trigger`);

      if (response.data.success) {
        setSuccess('Alert force triggered for testing!');
        fetchAlerts();
        setTimeout(() => setSuccess(''), 3000);
      } else {
        throw new Error(response.data.error || 'Failed to force trigger alert');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to force trigger alert');
    }
  };

  const manuallyCheckAlerts = async () => {
    try {
      const response = await axios.post(`${API_BASE_URL.replace('/currency', '/alerts')}/check-now`);

      if (response.data.success) {
        setSuccess('Manual alert check completed!');
        fetchAlerts();
        setTimeout(() => setSuccess(''), 3000);
      } else {
        throw new Error(response.data.error || 'Manual check failed');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Manual check failed');
    }
  };

  const getConditionSymbol = (condition) => {
    switch (condition) {
      case 'ABOVE': return '>';
      case 'BELOW': return '<';
      case 'EQUAL': return '=';
      default: return condition;
    }
  };

  const getStatusBadge = (alert) => {
    if (alert.isTriggered) {
      return <span className="badge bg-danger">🚨 Triggered</span>;
    }
    return alert.isActive ? 
      <span className="badge bg-success">Active</span> : 
      <span className="badge bg-secondary">Inactive</span>;
  };

  const SmsStatusBanner = () => {
    if (!smsStatus) return null;

    const getStatusColor = () => {
      if (smsStatus.twilioConnected) return 'success';
      if (smsStatus.twilioConfigured) return 'warning';
      return 'danger';
    };

    const getStatusText = () => {
      if (smsStatus.twilioConnected) return 'SMS Connected ✅';
      if (smsStatus.twilioConfigured) return 'SMS Configured ⚠️';
      return 'SMS Not Configured ❌';
    };

    return (
      <div className={`alert alert-${getStatusColor()} mb-3`}>
        <div className="d-flex justify-content-between align-items-center">
          <div>
            <strong>📱 SMS Status: {getStatusText()}</strong>
            {smsStatus.twilioPhoneNumber && (
              <small className="d-block">Twilio Number: {smsStatus.twilioPhoneNumber}</small>
            )}
            {smsStatus.error && (
              <small className="d-block text-danger">Error: {smsStatus.error}</small>
            )}
          </div>
          <button 
            className="btn btn-sm btn-outline-secondary"
            onClick={checkSmsStatus}
            title="Refresh SMS status"
          >
            🔄
          </button>
        </div>
      </div>
    );
  };

  const PhoneNumbersInput = ({ disabled = false }) => (
    <div className="mb-3">
      <label className="form-label">
        📱 Phone Numbers for SMS Alerts
        {!disabled && <small className="text-muted ms-1">(Add multiple numbers)</small>}
      </label>
      
      <div className="form-check form-switch mb-2">
        <input
          type="checkbox"
          className="form-check-input"
          checked={smsEnabled}
          onChange={(e) => setSmsEnabled(e.target.checked)}
          id="smsEnabled"
          disabled={disabled}
        />
        <label className="form-check-label" htmlFor="smsEnabled">
          Enable SMS notifications
        </label>
      </div>
      
      {smsEnabled && (
        <>
          {phoneNumbers.map((phone, index) => (
            <div key={index} className="input-group mb-2">
              <input
                type="tel"
                className={`form-control ${phone && !isValidPhoneNumber(phone) ? 'is-invalid' : ''}`}
                value={phone}
                onChange={(e) => updatePhoneNumber(index, e.target.value)}
                placeholder="+1234567890"
                pattern="\+[0-9\s\-\(\)]+"
                disabled={disabled}
              />
              {phoneNumbers.length > 1 && (
                <button
                  type="button"
                  className="btn btn-outline-danger"
                  onClick={() => removePhoneNumberField(index)}
                  disabled={disabled}
                >
                  ✕
                </button>
              )}
              {index === phoneNumbers.length - 1 && (
                <button
                  type="button"
                  className="btn btn-outline-success"
                  onClick={addPhoneNumberField}
                  disabled={disabled}
                >
                  +
                </button>
              )}
            </div>
          ))}
          
          <div className="form-text">
            Include country code. Example: +1 (234) 567-8900
            {getValidPhoneNumbers().length > 0 && (
              <span className="text-success ms-2">
                ✓ {getValidPhoneNumbers().length} valid number(s)
              </span>
            )}
            {phoneNumbers.some(phone => phone && !isValidPhoneNumber(phone)) && (
              <span className="text-danger ms-2">• Some numbers have invalid format</span>
            )}
          </div>
          
          {/* Test SMS Button */}
          {getValidPhoneNumbers().length > 0 && (
            <button
              type="button"
              className="btn btn-outline-info btn-sm mt-2"
              onClick={testSms}
              disabled={testingSms || disabled}
            >
              {testingSms ? (
                <>
                  <span className="spinner-border spinner-border-sm me-1"></span>
                  Testing {getValidPhoneNumbers().length} number(s)...
                </>
              ) : (
                `📲 Test SMS to ${getValidPhoneNumbers().length} number(s)`
              )}
            </button>
          )}
        </>
      )}
    </div>
  );

  // Mobile View
  if (isMobile) {
    return (
      <div className="mobile-alerts">
        <SmsStatusBanner />

        {/* Stats Cards */}
        <div className="row g-2 mb-3">
          <div className="col-3">
            <div className="card text-center bg-primary text-white">
              <div className="card-body p-2">
                <h6 className="card-title mb-0">Total</h6>
                <h4 className="mb-0">{stats.totalAlerts}</h4>
              </div>
            </div>
          </div>
          <div className="col-3">
            <div className="card text-center bg-success text-white">
              <div className="card-body p-2">
                <h6 className="card-title mb-0">Active</h6>
                <h4 className="mb-0">{stats.activeAlerts}</h4>
              </div>
            </div>
          </div>
          <div className="col-3">
            <div className="card text-center bg-danger text-white">
              <div className="card-body p-2">
                <h6 className="card-title mb-0">Triggered</h6>
                <h4 className="mb-0">{stats.triggeredAlerts}</h4>
              </div>
            </div>
          </div>
          <div className="col-3">
            <div className="card text-center bg-info text-white">
              <div className="card-body p-2">
                <h6 className="card-title mb-0">SMS</h6>
                <h4 className="mb-0">{stats.smsEnabledCount}</h4>
              </div>
            </div>
          </div>
        </div>

        {/* Action Buttons */}
        <div className="row g-2 mb-3">
          <div className="col-6">
            <button 
              className="btn btn-primary w-100"
              onClick={() => {
                setShowCreateForm(!showCreateForm);
                setEditingAlert(null);
              }}
              disabled={editingAlert}
            >
              {showCreateForm ? 'Cancel' : '+ Create Alert'}
            </button>
          </div>
          <div className="col-6">
            <button 
              className="btn btn-outline-primary w-100"
              onClick={manuallyCheckAlerts}
            >
              🔄 Check Now
            </button>
          </div>
        </div>

        {/* Create/Edit Form */}
        {(showCreateForm || editingAlert) && (
          <div className="card mb-3">
            <div className="card-body">
              <h6>{editingAlert ? 'Edit Phone Numbers' : 'Create New Alert'}</h6>
              <form onSubmit={editingAlert ? updateAlertPhoneNumbers : createAlert}>
                {!editingAlert && (
                  <>
                    <div className="mb-2">
                      <label className="form-label">From Currency</label>
                      <select 
                        className="form-select"
                        value={fromCurrency}
                        onChange={(e) => setFromCurrency(e.target.value)}
                      >
                        {Object.keys(currencyDetails).map(currency => (
                          <option key={currency} value={currency}>
                            {currencyDetails[currency].flag} {currency}
                          </option>
                        ))}
                      </select>
                    </div>
                    
                    <div className="mb-2">
                      <label className="form-label">To Currency</label>
                      <select 
                        className="form-select"
                        value={toCurrency}
                        onChange={(e) => setToCurrency(e.target.value)}
                      >
                        {Object.keys(currencyDetails).map(currency => (
                          <option key={currency} value={currency}>
                            {currencyDetails[currency].flag} {currency}
                          </option>
                        ))}
                      </select>
                    </div>
                    
                    <div className="mb-2">
                      <label className="form-label">Target Rate</label>
                      <input
                        type="number"
                        className="form-control"
                        step="0.0001"
                        value={targetRate}
                        onChange={(e) => setTargetRate(e.target.value)}
                        placeholder="Enter target rate"
                        required
                      />
                    </div>
                    
                    <div className="mb-2">
                      <label className="form-label">Condition</label>
                      <select 
                        className="form-select"
                        value={conditionType}
                        onChange={(e) => setConditionType(e.target.value)}
                      >
                        <option value="ABOVE">Rate Above Target</option>
                        <option value="BELOW">Rate Below Target</option>
                        <option value="EQUAL">Rate Equal to Target</option>
                      </select>
                    </div>
                  </>
                )}

                <PhoneNumbersInput disabled={!!editingAlert} />
                
                <div className="d-grid gap-2">
                  <button 
                    type="submit" 
                    className="btn btn-success"
                    disabled={loading || (smsEnabled && getValidPhoneNumbers().length === 0)}
                  >
                    {loading ? (
                      <>
                        <span className="spinner-border spinner-border-sm me-2"></span>
                        {editingAlert ? 'Updating...' : 'Creating...'}
                      </>
                    ) : (
                      editingAlert ? 'Update Phone Numbers' : 'Create Alert'
                    )}
                  </button>
                  
                  {editingAlert && (
                    <button 
                      type="button"
                      className="btn btn-secondary"
                      onClick={() => {
                        setEditingAlert(null);
                        resetForm();
                      }}
                    >
                      Cancel
                    </button>
                  )}
                </div>
              </form>
            </div>
          </div>
        )}

        {/* Alerts List */}
        <div className="alerts-list">
          {loading && alerts.length === 0 ? (
            <div className="text-center py-4">
              <div className="spinner-border text-primary" role="status">
                <span className="visually-hidden">Loading...</span>
              </div>
            </div>
          ) : alerts.length === 0 ? (
            <div className="text-center py-4 text-muted">
              <p>No alerts created yet</p>
              <p className="small">Create your first alert to get started</p>
            </div>
          ) : (
            alerts.map(alert => (
              <div key={alert.id} className={`card mb-2 ${alert.isTriggered ? 'border-danger' : ''}`}>
                <div className="card-body p-3">
                  <div className="d-flex justify-content-between align-items-start mb-2">
                    <div>
                      <h6 className="mb-1">
                        {currencyDetails[alert.fromCurrency]?.flag} {alert.fromCurrency} → 
                        {currencyDetails[alert.toCurrency]?.flag} {alert.toCurrency}
                      </h6>
                      <p className="mb-1">
                        <strong>
                          {getConditionSymbol(alert.conditionType)} {alert.targetRate}
                        </strong>
                      </p>
                      {alert.smsEnabled && alert.phoneNumbers && alert.phoneNumbers.length > 0 && (
                        <small className="text-info d-block">
                          📱 SMS to {alert.phoneNumbers.length} number(s)
                          {alert.smsSentCount > 0 && ` • Sent: ${alert.smsSentCount}`}
                        </small>
                      )}
                      {alert.isTriggered && alert.notificationMessage && (
                        <p className="text-danger small mb-1">
                          {alert.notificationMessage}
                        </p>
                      )}
                      {alert.triggeredAt && (
                        <small className="text-muted">
                          Triggered: {new Date(alert.triggeredAt).toLocaleString()}
                        </small>
                      )}
                    </div>
                    {getStatusBadge(alert)}
                  </div>
                  
                  <div className="btn-group w-100" role="group">
                    {!alert.isTriggered ? (
                      <button
                        className="btn btn-outline-secondary btn-sm"
                        onClick={() => toggleAlert(alert.id, !alert.isActive)}
                      >
                        {alert.isActive ? 'Pause' : 'Activate'}
                      </button>
                    ) : (
                      <button
                        className="btn btn-outline-warning btn-sm"
                        onClick={() => resetAlert(alert.id)}
                      >
                        Reset
                      </button>
                    )}
                    
                    <button
                      className="btn btn-outline-info btn-sm"
                      onClick={() => editAlertPhoneNumbers(alert)}
                      disabled={editingAlert}
                    >
                      Edit SMS
                    </button>
                    
                    <button
                      className="btn btn-outline-danger btn-sm"
                      onClick={() => deleteAlert(alert.id)}
                    >
                      Delete
                    </button>
                    
                    {process.env.NODE_ENV === 'development' && (
                      <button
                        className="btn btn-outline-dark btn-sm"
                        onClick={() => forceTriggerAlert(alert.id)}
                        title="Force trigger for testing"
                      >
                        Test
                      </button>
                    )}
                  </div>
                </div>
              </div>
            ))
          )}
        </div>

        {/* Error/Success Messages */}
        {error && (
          <div className="alert alert-danger alert-dismissible fade show mt-3" role="alert">
            {error}
            <button type="button" className="btn-close" onClick={() => setError('')}></button>
          </div>
        )}
        
        {success && (
          <div className="alert alert-success alert-dismissible fade show mt-3" role="alert">
            {success}
            <button type="button" className="btn-close" onClick={() => setSuccess('')}></button>
          </div>
        )}
      </div>
    );
  }

  // Desktop View
  return (
    <div className="alert-manager">
      <div className="card shadow-lg border-0">
        <div className="card-header bg-primary text-white py-3">
          <div className="d-flex justify-content-between align-items-center">
            <h4 className="mb-0">💰 Currency Alerts</h4>
            <div>
              {smsStatus && (
                <span className={`badge ${smsStatus.twilioConnected ? 'bg-success' : 'bg-warning'} me-2`}>
                  📱 {smsStatus.twilioConnected ? 'SMS Connected' : 'SMS Not Configured'}
                </span>
              )}
              <button 
                className="btn btn-light btn-sm me-2"
                onClick={manuallyCheckAlerts}
              >
                🔄 Check Now
              </button>
              <button 
                className="btn btn-success btn-sm"
                onClick={() => {
                  setShowCreateForm(!showCreateForm);
                  setEditingAlert(null);
                }}
                disabled={editingAlert}
              >
                {showCreateForm ? 'Cancel' : '+ Create Alert'}
              </button>
            </div>
          </div>
        </div>

        <div className="card-body">
          <SmsStatusBanner />

          {/* Stats Row */}
          <div className="row mb-4">
            <div className="col-md-2">
              <div className="card bg-primary text-white">
                <div className="card-body text-center">
                  <h5 className="card-title">Total Alerts</h5>
                  <h2 className="mb-0">{stats.totalAlerts}</h2>
                </div>
              </div>
            </div>
            <div className="col-md-2">
              <div className="card bg-success text-white">
                <div className="card-body text-center">
                  <h5 className="card-title">Active</h5>
                  <h2 className="mb-0">{stats.activeAlerts}</h2>
                </div>
              </div>
            </div>
            <div className="col-md-2">
              <div className="card bg-danger text-white">
                <div className="card-body text-center">
                  <h5 className="card-title">Triggered</h5>
                  <h2 className="mb-0">{stats.triggeredAlerts}</h2>
                </div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card bg-info text-white">
                <div className="card-body text-center">
                  <h5 className="card-title">SMS Alerts</h5>
                  <h2 className="mb-0">{stats.smsEnabledCount}</h2>
                </div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card bg-warning text-white">
                <div className="card-body text-center">
                  <h5 className="card-title">Phone Numbers</h5>
                  <h2 className="mb-0">{stats.totalPhoneNumbers}</h2>
                </div>
              </div>
            </div>
          </div>

          {/* Create/Edit Form */}
          {(showCreateForm || editingAlert) && (
            <div className="card mb-4">
              <div className="card-body">
                <h5>{editingAlert ? 'Edit Phone Numbers' : 'Create New Alert'}</h5>
                <form onSubmit={editingAlert ? updateAlertPhoneNumbers : createAlert}>
                  {!editingAlert && (
                    <div className="row">
                      <div className="col-md-3">
                        <label className="form-label">From Currency</label>
                        <select 
                          className="form-select"
                          value={fromCurrency}
                          onChange={(e) => setFromCurrency(e.target.value)}
                        >
                          {Object.keys(currencyDetails).map(currency => (
                            <option key={currency} value={currency}>
                              {currencyDetails[currency].flag} {currency} - {currencyDetails[currency].name}
                            </option>
                          ))}
                        </select>
                      </div>
                      
                      <div className="col-md-2">
                        <label className="form-label">To Currency</label>
                        <select 
                          className="form-select"
                          value={toCurrency}
                          onChange={(e) => setToCurrency(e.target.value)}
                        >
                          {Object.keys(currencyDetails).map(currency => (
                            <option key={currency} value={currency}>
                              {currencyDetails[currency].flag} {currency} - {currencyDetails[currency].name}
                            </option>
                          ))}
                        </select>
                      </div>
                      
                      <div className="col-md-2">
                        <label className="form-label">Target Rate</label>
                        <input
                          type="number"
                          className="form-control"
                          step="0.0001"
                          value={targetRate}
                          onChange={(e) => setTargetRate(e.target.value)}
                          placeholder="Enter target rate"
                          required
                        />
                      </div>
                      
                      <div className="col-md-2">
                        <label className="form-label">Condition</label>
                        <select 
                          className="form-select"
                          value={conditionType}
                          onChange={(e) => setConditionType(e.target.value)}
                        >
                          <option value="ABOVE">Rate Above Target</option>
                          <option value="BELOW">Rate Below Target</option>
                          <option value="EQUAL">Rate Equal to Target</option>
                        </select>
                      </div>
                    </div>
                  )}

                  <div className="row mt-3">
                    <div className="col-12">
                      <PhoneNumbersInput disabled={!!editingAlert} />
                    </div>
                  </div>
                  
                  {smsEnabled && getValidPhoneNumbers().length === 0 && (
                    <div className="alert alert-warning mt-2 mb-0 py-2">
                      <small>⚠️ Please enter at least one valid phone number with country code (e.g., +1234567890)</small>
                    </div>
                  )}
                  
                  <div className="mt-3">
                    <button 
                      type="submit" 
                      className="btn btn-success"
                      disabled={loading || (smsEnabled && getValidPhoneNumbers().length === 0)}
                    >
                      {loading ? (
                        <>
                          <span className="spinner-border spinner-border-sm me-2"></span>
                          {editingAlert ? 'Updating...' : 'Creating...'}
                        </>
                      ) : (
                        editingAlert ? 'Update Phone Numbers' : 'Create Alert'
                      )}
                    </button>
                    
                    {editingAlert && (
                      <button 
                        type="button"
                        className="btn btn-secondary ms-2"
                        onClick={() => {
                          setEditingAlert(null);
                          resetForm();
                        }}
                      >
                        Cancel
                      </button>
                    )}
                    
                    {smsEnabled && getValidPhoneNumbers().length > 0 && (
                      <span className="ms-2 text-success">
                        <small>✓ SMS enabled for {getValidPhoneNumbers().length} number(s)</small>
                      </span>
                    )}
                  </div>
                </form>
              </div>
            </div>
          )}

          {/* Alerts Table */}
          <div className="table-responsive">
            <table className="table table-striped table-hover">
              <thead className="table-dark">
                <tr>
                  <th>Currency Pair</th>
                  <th>Condition</th>
                  <th>Target Rate</th>
                  <th>SMS Numbers</th>
                  <th>Status</th>
                  <th>Created</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {loading && alerts.length === 0 ? (
                  <tr>
                    <td colSpan="7" className="text-center py-4">
                      <div className="spinner-border text-primary" role="status">
                        <span className="visually-hidden">Loading...</span>
                      </div>
                    </td>
                  </tr>
                ) : alerts.length === 0 ? (
                  <tr>
                    <td colSpan="7" className="text-center py-4 text-muted">
                      No alerts created yet. Create your first alert to get started.
                    </td>
                  </tr>
                ) : (
                  alerts.map(alert => (
                    <tr key={alert.id} className={alert.isTriggered ? 'table-danger' : ''}>
                      <td>
                        <strong>
                          {currencyDetails[alert.fromCurrency]?.flag} {alert.fromCurrency} → 
                          {currencyDetails[alert.toCurrency]?.flag} {alert.toCurrency}
                        </strong>
                        {alert.isTriggered && alert.notificationMessage && (
                          <div className="text-danger small mt-1">
                            {alert.notificationMessage}
                          </div>
                        )}
                      </td>
                      <td>
                        <span className="badge bg-secondary">
                          {getConditionSymbol(alert.conditionType)} {alert.targetRate}
                        </span>
                      </td>
                      <td>{alert.targetRate}</td>
                      <td>
                        {alert.smsEnabled && alert.phoneNumbers && alert.phoneNumbers.length > 0 ? (
                          <div>
                            <span className="badge bg-info">📱 {alert.phoneNumbers.length} number(s)</span>
                            {alert.smsSentCount > 0 && (
                              <small className="text-muted d-block">Sent: {alert.smsSentCount}</small>
                            )}
                          </div>
                        ) : (
                          <span className="text-muted">—</span>
                        )}
                      </td>
                      <td>{getStatusBadge(alert)}</td>
                      <td>
                        <small className="text-muted">
                          {new Date(alert.createdAt).toLocaleDateString()}
                        </small>
                      </td>
                      <td>
                        <div className="btn-group btn-group-sm">
                          {!alert.isTriggered ? (
                            <button
                              className="btn btn-outline-secondary"
                              onClick={() => toggleAlert(alert.id, !alert.isActive)}
                            >
                              {alert.isActive ? 'Pause' : 'Activate'}
                            </button>
                          ) : (
                            <button
                              className="btn btn-outline-warning"
                              onClick={() => resetAlert(alert.id)}
                            >
                              Reset
                            </button>
                          )}
                          
                          <button
                            className="btn btn-outline-info"
                            onClick={() => editAlertPhoneNumbers(alert)}
                            disabled={editingAlert}
                          >
                            Edit SMS
                          </button>
                          
                          <button
                            className="btn btn-outline-danger"
                            onClick={() => deleteAlert(alert.id)}
                          >
                            Delete
                          </button>
                          
                          {process.env.NODE_ENV === 'development' && (
                            <button
                              className="btn btn-outline-dark"
                              onClick={() => forceTriggerAlert(alert.id)}
                              title="Force trigger for testing"
                            >
                              Test
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Error/Success Messages */}
      {error && (
        <div className="alert alert-danger alert-dismissible fade show mt-3" role="alert">
          <strong>Error:</strong> {error}
          <button type="button" className="btn-close" onClick={() => setError('')}></button>
        </div>
      )}
      
      {success && (
        <div className="alert alert-success alert-dismissible fade show mt-3" role="alert">
          <strong>Success!</strong> {success}
          <button type="button" className="btn-close" onClick={() => setSuccess('')}></button>
        </div>
      )}
    </div>
  );
};

export default AlertManager;