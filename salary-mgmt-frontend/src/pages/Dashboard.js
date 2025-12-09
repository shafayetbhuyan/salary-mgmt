import { useEffect, useState } from 'react';
import { Card, CardContent, Typography, Grid, Alert } from '@mui/material';
import api from '../api/axiosInstance';

export default function Dashboard() {
  const [data, setData] = useState({});
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/salary/summary')
      .then(res => setData(res.data))
      .catch(() => setError('Failed to load summary'));
  }, []);

  return (
    <div style={{ padding: 20 }}>
      <Typography variant="h4" gutterBottom>Dashboard</Typography>
      {error && <Alert severity="error">{error}</Alert>}
      <Grid container spacing={3}>
        <Grid item xs={12} md={4}>
          <Card><CardContent><Typography color="textSecondary">Total Paid</Typography><Typography variant="h5">৳{data.totalPaidAllTime || data.totalPaid || 0}</Typography></CardContent></Card>
        </Grid>
        <Grid item xs={12} md={4}>
          <Card><CardContent><Typography color="textSecondary">Company Balance</Typography><Typography variant="h5">৳{data.companyRemainingBalance || data.remainingBalance || 0}</Typography></CardContent></Card>
        </Grid>
        <Grid item xs={12} md={4}>
          <Card><CardContent><Typography color="textSecondary">Last Payment</Typography><Typography variant="h5">{data.lastPaymentMonth || 'Never'}</Typography></CardContent></Card>
        </Grid>
      </Grid>
    </div>
  );
}