import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, RouterLink } from '@angular/router';
import { By } from '@angular/platform-browser';
import { Categorias } from './categorias';

describe('Categorias', () => {
  let component: Categorias;
  let fixture: ComponentFixture<Categorias>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Categorias],
      providers: [provideRouter([])]
    }).compileComponents();

    fixture = TestBed.createComponent(Categorias);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('muestra el encabezado principal', () => {
    const element = fixture.nativeElement as HTMLElement;

    expect(element.querySelector('h1')?.textContent).toContain('AudioTeca');
    expect(element.querySelector('header')?.textContent).toContain(
      'Tu espacio de vídeos accesibles'
    );
  });

  it('muestra las seis categorías disponibles', () => {
    const element = fixture.nativeElement as HTMLElement;
    const enlaces = element.querySelectorAll('a.boton-menu');

    expect(enlaces).toHaveLength(6);
    expect(Array.from(enlaces).map(enlace =>
      enlace.textContent?.replace(/\s+/g, ' ').trim()
    )).toEqual([
      '🎧 Podcasts',
      '📚 Audiolibros',
      '🎬 Películas',
      '❤️ Historias',
      '🎼 Musica',
      '💡 Otros'
    ]);
  });

  it('configura cada categoría como parámetro de biblioteca', () => {
    const enlaces = fixture.debugElement.queryAll(
      By.css('a.boton-menu')
    );
    const categoriasEsperadas = [
      'PODCAST',
      'AUDIOLIBRO',
      'PELICULA',
      'HISTORIA',
      'MUSICA',
      'OTROS'
    ];

    enlaces.forEach((enlace, indice) => {
      const routerLink = enlace.injector.get(RouterLink);

      expect(routerLink.href).toContain('/biblioteca');
      expect(routerLink.urlTree?.queryParams).toEqual({
        categoria: categoriasEsperadas[indice]
      });
    });
  });

  it('incluye un enlace para volver al inicio', () => {
    const volver = fixture.nativeElement.querySelector(
      'a.volver-inicio'
    ) as HTMLAnchorElement;

    expect(volver).toBeTruthy();
    expect(volver.getAttribute('href')).toBe('/');
    expect(volver.textContent).toContain('Volver al inicio');
  });
});
