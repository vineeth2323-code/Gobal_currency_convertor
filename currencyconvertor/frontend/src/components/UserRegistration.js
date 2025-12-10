import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useTranslation } from 'react-i18next';

const UserRegistration = ({ userId, isMobile, API_BASE_URL, onRegistrationComplete }) => {
  const { t } = useTranslation();
  
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [showRegistration, setShowRegistration] = useState(false);
  
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phoneNumber, setPhoneNumber] = useState('');
  const [notificationEnabled, setNotificationEnabled] = useState(true);

  useEffect(() => {
    checkUserExists();
  }, [userId]);

  const checkUserExists = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL.replace('/currency', '/users')}/${userId}/exists`);
      if (response.data.exists) {
        fetchUserProfile();
      } else {
        setShowRegistration(true);
      }
    } catch (err) {
      console.error('Error checking user:', err);
      setShowRegistration(true);
    }
  };

  const fetchUserProfile = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL.replace('/currency', '/users')}/${userId}`);
      if (response.data.success) {
        setUser(response.data.user);
        setName(response.data.user.name || '');
        setEmail(response.data.user.email || '');
        setPhoneNumber(response.data.user.phoneNumber || '');
        setNotificationEnabled(response.data.user.notificationEnabled !== false);
      }
    } catch (err) {
      console.error('Error fetching user profile:', err);
    }
  };

  const isValidPhoneNumber = (phone) => {
    if (!phone) return false;
    const cleaned = phone.replace(/[^\d+]/g, '');
    return cleaned.startsWith('+') && cleaned.length >= 11 && cleaned.length <= 16;
  };

  const registerUser = async (e) => {
    if (e) e.preventDefault();
    
    if (!name.trim()) {
      setError('Name is required');
      return;
    }

    if (phoneNumber && !isValidPhoneNumber(phoneNumber)) {
      setError('Please enter a valid phone number with country code (e.g., +1234567890)');
      return;
    }

    try {
      setLoading(true);
      const response = await axios.post(`${API_BASE_URL.replace('/currency', '/users')}/register`, {
        userId,
        name: name.trim(),
        email: email.trim() || null,
        phoneNumber: phoneNumber.trim() || null
      });

      if (response.data.success) {
        setUser(response.data.user);
        setSuccess('Registration completed successfully!');
        setShowRegistration(false);
        if (onRegistrationComplete) {
          onRegistrationComplete(response.data.user);
        }
        setTimeout(() => setSuccess(''), 5000);
      } else {
        throw new Error(response.data.error || 'Failed to register');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  const updateUser = async (e) => {
    if (e) e.preventDefault();
    
    if (!name.trim()) {
      setError('Name is required');
      return;
    }

    if (phoneNumber && !isValidPhoneNumber(phoneNumber)) {
      setError('Please enter a valid phone number with country code (e.g., +1234567890)');
      return;
    }

    try {
      setLoading(true);
      const response = await axios.put(`${API_BASE_URL.replace('/currency', '/users')}/${userId}`, {
        name: name.trim(),
        email: email.trim() || null,
        phoneNumber: phoneNumber.trim() || null,
        notificationEnabled
      });

      if (response.data.success) {
        setUser(response.data.user);
        setSuccess('Profile updated successfully!');
        setTimeout(() => setSuccess(''), 5000);
      } else {
        throw new Error(response.data.error || 'Failed to update profile');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Update failed');
    } finally {
      setLoading(false);
    }
  };

  const sendVerificationCode = async () => {
    if (!phoneNumber) {
      setError('Phone number is required');
      return;
    }

    if (!isValidPhoneNumber(phoneNumber)) {
      setError('Please enter a valid phone number with country code (e.g., +1234567890)');
      return;
    }

    try {
      setLoading(true);
      const response = await axios.post(`${API_BASE_URL.replace('/currency', '/users')}/${userId}/send-verification`);

      if (response.data.success) {
        setSuccess('Verification code sent to your phone!');
        setTimeout(() => setSuccess(''), 5000);
      } else {
        throw new Error(response.data.error || 'Failed to send verification code');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to send verification code');
    } finally {
      setLoading(false);
    }
  };

  const verifyPhoneNumber = async () => {
    try {
      setLoading(true);
      const response = await axios.post(`${API_BASE_URL.replace('/currency', '/users')}/${userId}/verify-phone`);

      if (response.data.success) {
        setUser(response.data.user);
        setSuccess('Phone number verified successfully!');
        setTimeout(() => setSuccess(''), 5000);
      } else {
        throw new Error(response.data.error || 'Failed to verify phone number');
      }
    } catch (err) {
      setError(err.response?.data?.error || err.message || 'Failed to verify phone number');
    } finally {
      setLoading(false);
    }
  };

  if (isMobile) {
    return (
      <div className="mobile-user-registration">
        {showRegistration && (
          <div className="card mb-3">
            <div className="card-body">
              <h6>Complete Your Profile</h6>
              <p className="text-muted small mb-3">
                Register to receive SMS alerts when your currency alerts trigger
              </p>
              
              <form onSubmit={registerUser}>
                <div className="mb-2">
                  <label className="form-label">Full Name *</label>
                  <input
                    type="text"
                    className="form-control"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    placeholder="Enter your full name"
                    required
                  />
                </div>
                
                <div className="mb-2">
                  <label className="form-label">Email</label>
                  <input
                    type="email"
                    className="form-control"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="your@email.com"
                  />
                </div>
                
                <div className="mb-3">
                  <label className="form-label">
                    📱 Phone Number for SMS Alerts
                  </label>
                  <input
                    type="tel"
                    className={`form-control ${phoneNumber && !isValidPhoneNumber(phoneNumber) ? 'is-invalid' : ''}`}
                    value={phoneNumber}
                    onChange={(e) => setPhoneNumber(e.target.value)}
                    placeholder="+1234567890"
                  />
                  <div className="form-text">
                    Include country code. You'll receive SMS when alerts trigger
                    {phoneNumber && !isValidPhoneNumber(phoneNumber) && (
                      <span className="text-danger"> • Invalid format. Use: +1234567890</span>
                    )}
                    {phoneNumber && isValidPhoneNumber(phoneNumber) && (
                      <span className="text-success"> • Valid format ✓</span>
                    )}
                  </div>
                </div>
                
                <button 
                  type="submit" 
                  className="btn btn-success w-100"
                  disabled={loading || (phoneNumber && !isValidPhoneNumber(phoneNumber))}
                >
                  {loading ? 'Registering...' : 'Complete Registration'}
                </button>
              </form>
            </div>
          </div>
        )}

        {user && (
          <div className="card">
            <div className="card-body">
              <h6>Your Profile</h6>
              
              <form onSubmit={updateUser}>
                <div className="mb-2">
                  <label className="form-label">Full Name</label>
                  <input
                    type="text"
                    className="form-control"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    required
                  />
                </div>
                
                <div className="mb-2">
                  <label className="form-label">Email</label>
                  <input
                    type="email"
                    className="form-control"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                  />
                </div>
                
                <div className="mb-2">
                  <label className="form-label">Phone Number</label>
                  <div className="input-group">
                    <input
                      type="tel"
                      className={`form-control ${phoneNumber && !isValidPhoneNumber(phoneNumber) ? 'is-invalid' : ''}`}
                      value={phoneNumber}
                      onChange={(e) => setPhoneNumber(e.target.value)}
                      placeholder="+1234567890"
                    />
                    {user.phoneNumber && !user.isPhoneVerified && (
                      <button
                        type="button"
                        className="btn btn-outline-warning"
                        onClick={sendVerificationCode}
                        disabled={loading || !isValidPhoneNumber(phoneNumber)}
                      >
                        Verify
                      </button>
                    )}
                  </div>
                  {user.isPhoneVerified && (
                    <small className="text-success">✓ Phone verified</small>
                  )}
                  {phoneNumber && !isValidPhoneNumber(phoneNumber) && (
                    <div className="text-danger small">
                      Invalid format. Use: +1234567890
                    </div>
                  )}
                </div>
                
                <div className="mb-3">
                  <div className="form-check">
                    <input
                      type="checkbox"
                      className="form-check-input"
                      checked={notificationEnabled}
                      onChange={(e) => setNotificationEnabled(e.target.checked)}
                      id="notificationsMobile"
                    />
                    <label className="form-check-label" htmlFor="notificationsMobile">
                      Enable SMS notifications
                    </label>
                  </div>
                </div>
                
                <button 
                  type="submit" 
                  className="btn btn-primary w-100"
                  disabled={loading || (phoneNumber && !isValidPhoneNumber(phoneNumber))}
                >
                  {loading ? 'Updating...' : 'Update Profile'}
                </button>
              </form>
            </div>
          </div>
        )}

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

  return (
    <div className="user-registration">
      <div className="card shadow-lg border-0">
        <div className="card-header bg-info text-white py-3">
          <h5 className="mb-0">👤 User Profile & SMS Alerts</h5>
        </div>
        
        <div className="card-body">
          {showRegistration && (
            <div className="alert alert-info">
              <h6>Complete Your Registration</h6>
              <p className="mb-0">Register to receive SMS notifications when your currency alerts trigger</p>
            </div>
          )}

          <form onSubmit={user ? updateUser : registerUser}>
            <div className="row">
              <div className="col-md-6">
                <div className="mb-3">
                  <label className="form-label">User ID</label>
                  <input
                    type="text"
                    className="form-control"
                    value={userId}
                    disabled
                  />
                  <div className="form-text">Your unique identifier</div>
                </div>
              </div>
              
              <div className="col-md-6">
                <div className="mb-3">
                  <label className="form-label">Full Name *</label>
                  <input
                    type="text"
                    className="form-control"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    placeholder="Enter your full name"
                    required
                  />
                </div>
              </div>
            </div>

            <div className="row">
              <div className="col-md-6">
                <div className="mb-3">
                  <label className="form-label">Email Address</label>
                  <input
                    type="email"
                    className="form-control"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="your@email.com"
                  />
                </div>
              </div>
              
              <div className="col-md-6">
                <div className="mb-3">
                  <label className="form-label">
                    📱 Phone Number for SMS Alerts
                  </label>
                  <div className="input-group">
                    <input
                      type="tel"
                      className={`form-control ${phoneNumber && !isValidPhoneNumber(phoneNumber) ? 'is-invalid' : ''}`}
                      value={phoneNumber}
                      onChange={(e) => setPhoneNumber(e.target.value)}
                      placeholder="+1234567890"
                    />
                    {user && user.phoneNumber && !user.isPhoneVerified && (
                      <button
                        type="button"
                        className="btn btn-outline-warning"
                        onClick={sendVerificationCode}
                        disabled={loading || !isValidPhoneNumber(phoneNumber)}
                      >
                        Send Code
                      </button>
                    )}
                  </div>
                  <div className="form-text">
                    Include country code. You'll receive SMS when alerts trigger
                    {user && user.isPhoneVerified && (
                      <span className="text-success ms-2">✓ Verified</span>
                    )}
                    {phoneNumber && !isValidPhoneNumber(phoneNumber) && (
                      <span className="text-danger ms-2">• Invalid format. Use: +1234567890</span>
                    )}
                  </div>
                </div>
              </div>
            </div>

            <div className="row">
              <div className="col-12">
                <div className="mb-3">
                  <div className="form-check form-switch">
                    <input
                      type="checkbox"
                      className="form-check-input"
                      checked={notificationEnabled}
                      onChange={(e) => setNotificationEnabled(e.target.checked)}
                      id="notifications"
                    />
                    <label className="form-check-label" htmlFor="notifications">
                      Enable SMS notifications for currency alerts
                    </label>
                  </div>
                </div>
              </div>
            </div>

            <div className="d-flex gap-2">
              <button 
                type="submit" 
                className="btn btn-primary"
                disabled={loading || (phoneNumber && !isValidPhoneNumber(phoneNumber))}
              >
                {loading ? (
                  <>
                    <span className="spinner-border spinner-border-sm me-2"></span>
                    {user ? 'Updating...' : 'Registering...'}
                  </>
                ) : (
                  user ? 'Update Profile' : 'Complete Registration'
                )}
              </button>
              
              {user && user.phoneNumber && !user.isPhoneVerified && (
                <button
                  type="button"
                  className="btn btn-success"
                  onClick={verifyPhoneNumber}
                  disabled={loading}
                >
                  Verify Phone
                </button>
              )}
            </div>
          </form>
        </div>
      </div>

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

export default UserRegistration;