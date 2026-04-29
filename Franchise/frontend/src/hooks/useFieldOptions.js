import { useState, useEffect } from 'react';
import { apiClient } from '../services/apiClient';

export const useFieldOptions = (fieldType) => {
  const [options, setOptions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchOptions = async () => {
      try {
        setLoading(true);
        const response = await apiClient.get(`/fields/${fieldType}`);
        if (response.data.success) {
          setOptions(response.data.data);
          setError(null);
        }
      } catch (err) {
        console.error(`Error fetching ${fieldType} options:`, err);
        setError(`Failed to load ${fieldType} options`);
        setOptions([]);
      } finally {
        setLoading(false);
      }
    };

    if (fieldType) {
      fetchOptions();
    }
  }, [fieldType]);

  return { options, loading, error };
};
