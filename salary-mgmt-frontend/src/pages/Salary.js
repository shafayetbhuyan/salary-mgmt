import { useState, useEffect } from 'react';
import { Button, TextField, Alert, Box, Typography } from '@mui/material';
import api from '../api/axiosInstance';

export default function Salary() {
  const [lowest, setLowest] = useState(30000);
  const [balance, setBalance] = useState(0);
  const [sheet, setSheet] = useState([]);
  const [msg, setMsg] = useState('');
  const [fund, setFund] = useState(0);
  const [showAddFunds, setShowAddFunds] = useState(true); // Always show, as per original

  useEffect(() => {
    // Fetch initial company balance from summary
    api.get('/salary/summary')
      .then(res => setBalance(res.data.companyRemainingBalance || res.data.remainingBalance || 0))
      .catch(() => {});
  }, []);

  const calc = () => api.post('/salary/calculate', { lowestBasic: lowest }).then(res => setSheet(res.data));

  const pay = async () => {
    try {
      const res = await api.post('/salary/pay', { lowestBasic: lowest, companyInitialBalance: balance });
      setMsg(res.data);
      calc();
      // Update balance after pay
      api.get('/salary/summary')
        .then(res => setBalance(res.data.companyRemainingBalance || res.data.remainingBalance || 0));
    } catch (err) {
      const errorMsg = err.response?.data || 'Payment failed';
      setMsg(errorMsg);
      if (errorMsg.toLowerCase().includes('insufficient')) {
        alert('Insufficient funds. Please add more.');
      }
    }
  };

  const addFund = () => {
    api.post('/salary/add-funds', { amount: fund })
      .then(() => {
        setMsg(`Added ${fund}`);
        setFund(0);
        // Update balance
        api.get('/salary/summary')
          .then(res => setBalance(res.data.companyRemainingBalance || res.data.remainingBalance || 0));
      });
  };

  return (
    <Box m={3}>
      <Typography variant="h5" gutterBottom>Salary Payment</Typography>
      <TextField label="Lowest Basic" type="number" value={lowest} onChange={e => setLowest(+e.target.value)} sx={{ mr: 2 }} />
      <TextField label="Company Balance" type="number" value={balance} onChange={e => setBalance(+e.target.value)} sx={{ mr: 2 }} disabled />
      <Button variant="outlined" onClick={calc}>Calculate</Button>
      <Button variant="contained" onClick={pay} sx={{ ml: 2 }}>Pay All</Button>
      {msg && <Alert severity={msg.toLowerCase().includes('success') ? 'success' : 'warning'} sx={{ mt: 2 }}>{msg}</Alert>}

      {showAddFunds && (
        <Box mt={3}>
          <TextField label="Add Funds" type="number" value={fund} onChange={e => setFund(+e.target.value)} />
          <Button onClick={addFund} variant="outlined" sx={{ ml: 2 }}>Add</Button>
        </Box>
      )}

      {sheet.length > 0 && (
        <Box mt={3}>
          <Typography variant="h6">Salary Sheet</Typography>
          <table style={{ width: '100%', borderCollapse: 'collapse', marginTop: 10 }}>
            <thead>
              <tr style={{ background: '#f5f5f5' }}>
                <th style={th}>ID</th><th style={th}>Name</th><th style={th}>Grade</th><th style={th}>Basic</th><th style={th}>House</th><th style={th}>Medical</th><th style={th}>Total</th>
              </tr>
            </thead>
            <tbody>
              {sheet.map(s => (
                <tr key={s.employeeId}>
                  <td style={td}>{s.employeeId}</td>
                  <td style={td}>{s.name}</td>
                  <td style={td}>{s.gradeRank}</td>
                  <td style={td}>{s.basic}</td>
                  <td style={td}>{s.houseRent}</td>
                  <td style={td}>{s.medical}</td>
                  <td style={td}>{s.totalSalary}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </Box>
      )}
    </Box>
  );
}

const th = { border: '1px solid #ddd', padding: 8, textAlign: 'center' };
const td = { border: '1px solid #ddd', padding: 8 };