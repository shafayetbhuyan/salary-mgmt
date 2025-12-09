import { useState, useEffect } from 'react';
import { Button, TextField, Alert, Box, Typography } from '@mui/material';
import api from '../api/axiosInstance';

export default function SalaryTransaction() {

  const [sheet, setSheet] = useState([]);

  useEffect(() => {

    api.get('/salary/transaction')
      .then(res => setSheet(res.data))
      .catch(() => {});
  }, []);


  return (
    <Box m={3}>

      {sheet.length > 0 && (
        <Box mt={3}>
          <Typography variant="h6">Salary Sheet</Typography>
          <table style={{ width: '100%', borderCollapse: 'collapse', marginTop: 10 }}>
            <thead>
              <tr style={{ background: '#f5f5f5' }}>
                <th style={th}>Month</th><th style={th}>Employee</th><th style={th}>Grade</th><th style={th}>Basic</th><th style={th}>House</th><th style={th}>Medical</th><th style={th}>Total</th>
              </tr>
            </thead>
            <tbody>
              {sheet.map(s => (
                <tr key={s.id}>
                  <td style={td}>{s.paymentMonth}</td>
                  <td style={td}>{s.employeeName}</td>
                  <td style={td}>{s.gradeRank}</td>
                  <td style={td}>{Math.round((s.amountPaid / 1.35))}</td>
                  <td style={td}>{Math.round((s.amountPaid / 1.35) * 0.20)}</td>
                  <td style={td}>{Math.round((s.amountPaid / 1.35) * 0.15)}</td>
                  <td style={td}>{s.amountPaid}</td>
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