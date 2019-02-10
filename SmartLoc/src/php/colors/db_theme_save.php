<?php

require __DIR__ . '/../utils/get_http_arg.php';
require __DIR__ . '/colors_make.php';


//==============================================================================
$name = getPost('name');
$theme = getPost('themeObj', false, 'json');
$id = getPost('id');
$data = saveTheme($name, $theme, $id);
sendCleanBuffer($data);
