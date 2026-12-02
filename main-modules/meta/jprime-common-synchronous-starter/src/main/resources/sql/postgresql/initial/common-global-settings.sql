delete from jprime_globalsettings.jp_globalsettings where code in (
  'files.limits.allowExts.enabled',
  'files.limits.allowExts',
  'files.limits.maxFileSize',
  'files.limits.maxArchiveFilesSize',
  'files.limits.maxUploadFileCount'
);

insert into jprime_globalsettings.jp_globalsettings(code, property, value)
values   ('files.limits.allowExts.enabled',
          '{"code": "files.limits.allowExts.enabled", "name": "Ограничивать загрузку разрешенными расширениями файлов", "type": "boolean", "mandatory": false}',
          '{"booleanValue": true}'),
          ('files.limits.allowExts',
         '{"code": "files.limits.allowExts", "name": "Разрешенные для загрузки расширения файлов", "type": "stringArray", "mandatory": false}',
         '{"stringArrayValue": ["pdf","doc","docx","xls","xlsx","ppt","pptx","jpg","jpeg","png","xml","zip","rar","7z","txt","csv","rtf","html","sig","p7s"]}'),
         ('files.limits.maxFileSize',
        '{"code": "files.limits.maxFileSize", "name": "Максимальный размер загружаемого файла (Мб)", "type": "integer", "min":5, "mandatory": false}',
        '{"intValue":10}'),
        ('files.limits.maxArchiveFilesSize',
        '{"code": "files.limits.maxArchiveFilesSize", "name": "Максимальный размер файлов в архиве (Мб)", "type": "integer", "min":5, "mandatory": false}',
        '{"intValue":10}'),
        ('files.limits.maxUploadFileCount',
        '{"code": "files.limits.maxUploadFileCount", "name": "Максимальное количество файлов за одну загрузку", "type": "integer", "min":0, "mandatory": false}',
        '{"intValue":null}')
on conflict (code)
do update set property = excluded.property, value = excluded.value;