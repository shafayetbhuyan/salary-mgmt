import { useEffect, useState } from 'react';
import {
  DataGrid,
  GridToolbarContainer,
  GridToolbarExport,
} from '@mui/x-data-grid';
import {
  Button,
  Dialog,
  TextField,
  Box,
  IconButton,
  CircularProgress,
  Typography,
} from '@mui/material';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import api from '../api/axiosInstance';
import BankAccountDialog from '../components/BankAccountDialog';

export default function Employees() {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [empOpen, setEmpOpen] = useState(false);
  const [bankOpen, setBankOpen] = useState(false);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [selectedBank, setSelectedBank] = useState(null);
  const [selectedId, setSelectedId] = useState(null);

  const [form, setForm] = useState({
    employeeId: '',
    name: '',
    gradeRank: 6,
    address: '',
    mobile: '',
  });

  const isEditEmp = !!selectedEmployee;

  useEffect(() => {
    fetchEmployees();
  }, []);

  useEffect(() => {
    if (isEditEmp && selectedEmployee) {
      setForm({
        employeeId: selectedEmployee.employeeId || '',
        name: selectedEmployee.name || '',
        gradeRank: selectedEmployee.gradeRank || 6,
        address: selectedEmployee.address || '',
        mobile: selectedEmployee.mobile || '',
      });
    } else {
      setForm({ employeeId: '', name: '', gradeRank: 6, address: '', mobile: '' });
    }
  }, [selectedEmployee, isEditEmp]);

  const fetchEmployees = async () => {
    setLoading(true);
    try {
      const res = await api.get('/employees');
      const data = Array.isArray(res.data) ? res.data : [];
      setRows(data);
    } catch (err) {
      console.error(err);
      alert('Failed to load employees');
      setRows([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSaveEmployee = async () => {
    if (!/^\d{4}$/.test(form.employeeId)) return alert('ID must be 4 digits');
    if (!form.name.trim()) return alert('Name is required');
    if (form.gradeRank < 1 || form.gradeRank > 6) return alert('Grade 1–6');
    if (!/^\d{11}$/.test(form.mobile)) return alert('Mobile must be 11 digits');

    const payload = {
      employeeId: form.employeeId,
      name: form.name,
      gradeRank: form.gradeRank,
      address: form.address,
      mobile: form.mobile,
    };

    try {
      if (isEditEmp) {
        await api.put(`/employees/${selectedEmployee.id}`, payload);
      } else {
        await api.post('/employees', payload);
      }
      setEmpOpen(false);
      fetchEmployees();
    } catch (err) {
      alert(err.response?.data || 'Save failed');
    }
  };

  const handleDeleteEmployee = (id) => {
    if (window.confirm('Delete employee?')) {
      api.delete(`/employees/${id}`).then(fetchEmployees);
    }
  };

  const handleDeleteBank = (bankId) => {
    if (window.confirm('Delete bank account?')) {
      api.delete(`/bank-accounts/${bankId}`).then(fetchEmployees);
    }
  };

  const CustomToolbar = () => (
    <GridToolbarContainer>
      {/* <GridToolbarExport csvOptions={{ fileName: 'employees' }} /> */}
    </GridToolbarContainer>
  );

  const columns = [
    { field: 'employeeId', headerName: 'Emp ID', width: 110 },
    { field: 'name', headerName: 'Name', width: 220 },
    { field: 'gradeRank', headerName: 'Grade', width: 100 },
    { field: 'address', headerName: 'Address', width: 200 },
    { field: 'mobile', headerName: 'Mobile', width: 150 },
    {
      field: 'bank',
      headerName: 'Bank Account',
      width: 260,
      renderCell: (params) => {
        if (!params.row) return '—';
        const bank = params.row.bankAccount;
        if (!bank) return '—';
        return `${bank.bankName || ''} (${bank.accountNumber || ''})`.trim() || '—';
      },
    },
    {
      field: 'actions',
      headerName: 'Actions',
      width: 120,
      sortable: false,
      renderCell: (params) => {
        if (!params.row) return null;
        return (
          <Box>
            <IconButton size="small" onClick={() => { setSelectedEmployee(params.row); setEmpOpen(true); }}>
              <EditIcon />
            </IconButton>
            <IconButton size="small" color="error" onClick={() => handleDeleteEmployee(params.row.id)}>
              <DeleteIcon />
            </IconButton>
          </Box>
        );
      },
    },
    {
      field: 'bankActions',
      headerName: 'Bank',
      width: 180,
      sortable: false,
      renderCell: (params) => {
        if (!params.row) return null;
        const hasBank = !!params.row.bankAccount;
        return (
          <Box>
            <Button
              size="small"
              variant={hasBank ? 'outlined' : 'contained'}
              onClick={() => {
                setSelectedId(params.row.id);
                setSelectedBank(params.row.bankAccount);
                setBankOpen(true);
              }}
            >
              {hasBank ? 'Edit' : 'Add'}
            </Button>
            {hasBank && (
              <Button size="small" color="error" onClick={() => handleDeleteBank(params.row.bankAccount.id)}>
                Delete
              </Button>
            )}
          </Box>
        );
      },
    },
  ];

  return (
    <Box m={3}>
      <Typography variant="h5" gutterBottom>Employees</Typography>

      <Button variant="contained" onClick={() => { setSelectedEmployee(null); setEmpOpen(true); }} sx={{ mb: 2 }}>
        Add Employee
      </Button>

      <Box sx={{ height: 620, width: '100%' }}>
        {loading ? (
          <Box display="flex" justifyContent="center" alignItems="center" height="100%">
            <CircularProgress />
          </Box>
        ) : (
          <DataGrid
            rows={rows}
            columns={columns}
            getRowId={(row) => row.id}
            loading={loading}
            slots={{ toolbar: CustomToolbar }}
            disableRowSelectionOnClick
            pageSizeOptions={[10, 25, 50]}
          />
        )}
      </Box>

      <Dialog open={empOpen} onClose={() => setEmpOpen(false)} maxWidth="sm" fullWidth>
        <Box p={3}>
          <Typography variant="h6" gutterBottom>
            {isEditEmp ? 'Edit' : 'Add'} Employee
          </Typography>
          <TextField label="ID (4 digits)" value={form.employeeId} onChange={e => setForm({ ...form, employeeId: e.target.value })} fullWidth margin="normal" disabled={isEditEmp} inputProps={{ maxLength: 4 }} />
          <TextField label="Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} fullWidth margin="normal" />
          <TextField label="Grade (1-6)" type="number" value={form.gradeRank} onChange={e => setForm({ ...form, gradeRank: +e.target.value })} fullWidth margin="normal" InputProps={{ inputProps: { min: 1, max: 6 } }} />
          <TextField label="Address" value={form.address} onChange={e => setForm({ ...form, address: e.target.value })} fullWidth margin="normal" />
          <TextField label="Mobile" value={form.mobile} onChange={e => setForm({ ...form, mobile: e.target.value })} fullWidth margin="normal" inputProps={{ maxLength: 11 }} />
          <Box mt={2} display="flex" gap={2}>
            <Button onClick={handleSaveEmployee} variant="contained" fullWidth>{isEditEmp ? 'Update' : 'Save'}</Button>
            <Button onClick={() => setEmpOpen(false)} variant="outlined" fullWidth>Cancel</Button>
          </Box>
        </Box>
      </Dialog>

      <BankAccountDialog open={bankOpen} onClose={() => setBankOpen(false)} employeeId={selectedId} existingBank={selectedBank} onSave={fetchEmployees} />
    </Box>
  );
}