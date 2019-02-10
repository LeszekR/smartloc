<?php

require __DIR__ . '/../utils/get_http_arg.php';
require __DIR__ . '/colors_make.php';
require __DIR__ . '/../utils/send_http_response.php';


//==============================================================================
$name = getPost('name');
$theme = getPost('themeObj', false, 'json');
$id = getPost('id');
$data = saveTheme($name, $theme, $id);

if ($data === false) {
    sendHttpResponse(403, 'theme_is_locked');
}
else {
    sendCleanBuffer($data);
}
