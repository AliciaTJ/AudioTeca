import { Routes } from '@angular/router';
import { InicioComponent } from './pages/inicio/inicio';
import { Biblioteca} from './pages/biblioteca/biblioteca';
import { Categorias} from './pages/categorias/categorias';

export const routes: Routes = [
  {
    path: '',
    component: InicioComponent
  },
  {
    path: 'biblioteca',
    component: Biblioteca
  },
  {
      path: 'categorias',
      component: Categorias
    },
  {
    path: '**',
    redirectTo: ''
  }
];
