import { Component, Input, Output, EventEmitter } from '@angular/core';
import { NgIf, NgClass,CommonModule  } from '@angular/common';

@Component({
  imports: [NgIf, NgClass ],
  selector: 'app-dialogo',
    standalone: true,
  styleUrl: './dialogo.css',
  templateUrl: './dialogo.html',
})
export class Dialogo {


@Input() mensaje: string = '';
@Input() tipo: 'aceptar' | 'error' | 'confirmacion' = 'aceptar';
@Output() respuesta = new EventEmitter<boolean>();


  visible: boolean = true;

cerrar(): void {
  this.visible = false;
  this.respuesta.emit(true);
}

cancelar(): void {
  this.visible = false;
  this.respuesta.emit(false);
}

}
