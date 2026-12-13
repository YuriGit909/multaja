import '@fontsource-variable/public-sans';
import '../admin/admin.css';

import { Outlet } from 'react-router-dom';

export function AreaProprietario() {
  return (
    <div className="adm">
      <Outlet />
    </div>
  );
}
