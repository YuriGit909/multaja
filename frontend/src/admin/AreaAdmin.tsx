import '@fontsource-variable/public-sans';
import './admin.css';

import { Outlet } from 'react-router-dom';

export function AreaAdmin() {
  return (
    <div className="adm">
      <Outlet />
    </div>
  );
}
