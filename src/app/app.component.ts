// ...existing code...
import { Component, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
// ...existing code...

@Component({
  // ...existing code...
})
export class AppComponent implements OnInit {
  // ...existing code...

  constructor(private snackBar: MatSnackBar) {}

  ngOnInit() {
    this.snackBar.open('¡Bienvenido a la aplicación!', 'Cerrar', {
      duration: 3000,
      verticalPosition: 'top'
    });
  }

  // ...existing code...
}

