import { Dialog, Box, TextField, Button, Select, MenuItem, FormControl, InputLabel, Typography } from '@mui/material';
import { useState, useEffect } from 'react';
import api from '../api/axiosInstance';

export default function BankAccountDialog({ open, onClose, employeeId, existingBank, onSave }) {
  const [form, setForm] = useState({
    accountType: 'savings',
    accountName: '',
    accountNumber: '',
    balance: 0,
    bankName: '',
    branchName: ''
  });

  const isEdit = !!existingBank;

  useEffect(() => {
    if (isEdit && existingBank) {
      setForm({
        accountType: existingBank.type || 'savings',
        accountName: existingBank.name || '',
        accountNumber: existingBank.number || '',
        balance: existingBank.balance || 0,
        bankName: existingBank.bank || '',
        branchName: existingBank.branch || ''
      });
    } else {
      setForm({
        accountType: 'savings',
        accountName: '',
        accountNumber: '',
        balance: 0,
        bankName: '',
        branchName: ''
      });
    }
  }, [existingBank, isEdit]);

  const handleSave = () => {
    let body = { ...form };
    let promise;
    if (isEdit) {
      promise = api.put(`/bank-accounts/${existingBank.id}`, body);
    } else {
      body.employee = { id: employeeId };
      promise = api.post(`/bank-accounts/${employeeId}/bank`, body);
    }
    promise
      .then(() => { onSave(); onClose(); })
      .catch(err => alert(err.response?.data || 'Failed to save bank account'));
  };

  return (
    <Dialog open={open} onClose={onClose}>
      <Box p={3} minWidth={400}>
        <Typography variant="h6">{isEdit ? 'Edit' : 'Add'} Bank Account</Typography>
        <FormControl fullWidth margin="normal">
          <InputLabel>Account Type</InputLabel>
          <Select value={form.accountType} onChange={e => setForm({...form, accountType: e.target.value})}>
            <MenuItem value="savings">Savings</MenuItem>
            <MenuItem value="current">Current</MenuItem>
          </Select>
        </FormControl>
        <TextField label="Account Name" fullWidth margin="normal" value={form.accountName} onChange={e => setForm({...form, accountName: e.target.value})} />
        <TextField label="Account Number" fullWidth margin="normal" value={form.accountNumber} onChange={e => setForm({...form, accountNumber: e.target.value})} />
        <TextField label="Initial Balance" type="number" fullWidth margin="normal" value={form.balance} onChange={e => setForm({...form, balance: +e.target.value})} />
        <TextField label="Bank Name" fullWidth margin="normal" value={form.bankName} onChange={e => setForm({...form, bankName: e.target.value})} />
        <TextField label="Branch" fullWidth margin="normal" value={form.branchName} onChange={e => setForm({...form, branchName: e.target.value})} />
        <Button onClick={handleSave} variant="contained" fullWidth sx={{ mt: 2 }}>Save Bank Account</Button>
      </Box>
    </Dialog>
  );
}