import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { PortalApiService } from './portal-api.service';

describe('PortalApiService', () => {
  let service: PortalApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(PortalApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('requests navigation with a comma-separated scope set', () => {
    service.navigation(['analytics:read', 'content:read']).subscribe(result => {
      expect(result.totalApplications).toBe(2);
    });

    const request = http.expectOne('/api/v1/navigation?scopes=analytics:read,content:read');
    expect(request.request.method).toBe('GET');
    request.flush({ groups: [], totalApplications: 2 });
  });

  it('reads activity from the independently routed service', () => {
    service.activities().subscribe(events => expect(events).toEqual([]));

    const request = http.expectOne('/activity-api/v1/events');
    expect(request.request.method).toBe('GET');
    request.flush([]);
  });

  it('adds the catalog query only when supplied', () => {
    service.catalog('analytics').subscribe();

    const request = http.expectOne('/api/v1/catalog?query=analytics');
    expect(request.request.method).toBe('GET');
    request.flush([]);
  });
});
